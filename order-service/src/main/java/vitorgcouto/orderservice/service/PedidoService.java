package vitorgcouto.orderservice.service;

import org.springframework.stereotype.Service;
import vitorgcouto.orderservice.dto.PedidoRequest;
import vitorgcouto.orderservice.dto.PedidoResponse;
import vitorgcouto.orderservice.entity.Pedido;
import vitorgcouto.orderservice.entity.StatusPedido;
import vitorgcouto.orderservice.event.PedidoEventPublisher;
import vitorgcouto.orderservice.exception.PedidoNaoEncontradoException;
import vitorgcouto.orderservice.exception.TransicaoInvalidaException;
import vitorgcouto.orderservice.repository.PedidoRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository repository;
    private final PedidoEventPublisher publisher;

    public PedidoService(PedidoRepository repository, PedidoEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    public PedidoResponse criar(PedidoRequest request, Long usuarioId) {
        Pedido pedido = new Pedido();
        pedido.setProduto(request.produto());
        pedido.setEndereco(request.endereco());
        pedido.setUsuarioId(usuarioId);
        pedido.setStatus(StatusPedido.CRIADO);
        pedido.setCriadaEm(LocalDateTime.now());

        Pedido salvo = repository.save(pedido);
        publisher.pedidoCriado(salvo);
        return paraResponse(salvo);
    }

    /** CLIENTE só enxerga os próprios pedidos; para os demais perfis, passe cliente=false. */
    public PedidoResponse buscar(Long id, Long usuarioId, boolean cliente) {
        Pedido pedido = repository.findById(id).orElseThrow(() -> new PedidoNaoEncontradoException(id));
        if (cliente && !pedido.getUsuarioId().equals(usuarioId)) {
            throw new PedidoNaoEncontradoException(id); // 404 e não 403: não revela que o pedido existe
        }
        return paraResponse(pedido);
    }

    public List<PedidoResponse> listarDoUsuario(Long usuarioId) {
        return repository.findByUsuarioId(usuarioId).stream().map(this::paraResponse).toList();
    }

    public List<PedidoResponse> listarTodos() {
        return repository.findAll().stream().map(this::paraResponse).toList();
    }

    public PedidoResponse mudarStatus(Long id, StatusPedido novo) {
        Pedido pedido = repository.findById(id).orElseThrow(() -> new PedidoNaoEncontradoException(id));
        return transicionar(pedido, novo);
    }

    /** Cancelar é só uma transição para CANCELADO: o enum já só permite a partir de CRIADO. */
    public PedidoResponse cancelar(Long id, Long usuarioId, boolean admin) {
        Pedido pedido = repository.findById(id).orElseThrow(() -> new PedidoNaoEncontradoException(id));
        if (!admin && !pedido.getUsuarioId().equals(usuarioId)) {
            throw new PedidoNaoEncontradoException(id);
        }
        return transicionar(pedido, StatusPedido.CANCELADO);
    }

    private PedidoResponse transicionar(Pedido pedido, StatusPedido novo) {
        if (!pedido.getStatus().podeIrPara(novo)) {
            throw new TransicaoInvalidaException(pedido.getStatus(), novo);
        }
        pedido.setStatus(novo);
        Pedido salvo = repository.save(pedido);
        publisher.statusAlterado(salvo);
        return paraResponse(salvo);
    }

    private PedidoResponse paraResponse(Pedido p) {
        return new PedidoResponse(p.getId(), p.getProduto(), p.getEndereco(), p.getStatus(), p.getCriadaEm());
    }
}
