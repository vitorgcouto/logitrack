package vitorgcouto.deliveryservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vitorgcouto.deliveryservice.dto.EntregaResponse;
import vitorgcouto.deliveryservice.dto.EntregadorRequest;
import vitorgcouto.deliveryservice.dto.EntregadorResponse;
import vitorgcouto.deliveryservice.entity.Entrega;
import vitorgcouto.deliveryservice.entity.Entregador;
import vitorgcouto.deliveryservice.entity.StatusEntrega;
import vitorgcouto.deliveryservice.event.OrderCreatedEvent;
import vitorgcouto.deliveryservice.event.OrderStatusChangedEvent;
import vitorgcouto.deliveryservice.exception.EntregaNaoEncontradaException;
import vitorgcouto.deliveryservice.exception.EntregadorJaCadastradoException;
import vitorgcouto.deliveryservice.exception.EntregadorNaoEncontradoException;
import vitorgcouto.deliveryservice.repository.EntregaRepository;
import vitorgcouto.deliveryservice.repository.EntregadorRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EntregaService {

    private static final Logger log = LoggerFactory.getLogger(EntregaService.class);

    private final EntregaRepository entregaRepository;
    private final EntregadorRepository entregadorRepository;

    public EntregaService(EntregaRepository entregaRepository, EntregadorRepository entregadorRepository) {
        this.entregaRepository = entregaRepository;
        this.entregadorRepository = entregadorRepository;
    }

    // ---------- reação aos eventos do Kafka ----------

    /** order-created: cria a entrega e atribui o primeiro entregador disponível. */
    @Transactional
    public void atribuir(OrderCreatedEvent evento) {
        if (entregaRepository.findByPedidoId(evento.pedidoId()).isPresent()) {
            return; // o Kafka pode entregar a mesma mensagem duas vezes: ignorar é seguro
        }
        Entrega entrega = new Entrega();
        entrega.setPedidoId(evento.pedidoId());
        entrega.setCriadaEm(LocalDateTime.now());
        entrega.setStatus(StatusEntrega.AGUARDANDO_ENTREGADOR);

        entregadorRepository.findFirstByDisponivelTrueOrderByIdAsc().ifPresentOrElse(entregador -> {
            entregador.setDisponivel(false);
            entregadorRepository.save(entregador);
            entrega.setEntregadorId(entregador.getId());
            entrega.setStatus(StatusEntrega.ATRIBUIDA);
        }, () -> log.warn("Nenhum entregador disponível para o pedido {}", evento.pedidoId()));

        entregaRepository.save(entrega);
    }

    /** order-status-changed: ao entregar ou cancelar, fecha a entrega e libera o entregador. */
    @Transactional
    public void atualizarPorStatus(OrderStatusChangedEvent evento) {
        boolean entregue = "ENTREGUE".equals(evento.status());
        boolean cancelado = "CANCELADO".equals(evento.status());
        if (!entregue && !cancelado) {
            return;
        }
        entregaRepository.findByPedidoId(evento.pedidoId()).ifPresent(entrega -> {
            entrega.setStatus(entregue ? StatusEntrega.CONCLUIDA : StatusEntrega.CANCELADA);
            entregaRepository.save(entrega);
            if (entrega.getEntregadorId() != null) {
                entregadorRepository.findById(entrega.getEntregadorId()).ifPresent(e -> {
                    e.setDisponivel(true);
                    entregadorRepository.save(e);
                });
            }
            atribuirPendente();
        });
    }

    /** Se havia entrega esperando e agora tem entregador livre, atribui. */
    private void atribuirPendente() {
        entregaRepository.findFirstByStatusOrderByIdAsc(StatusEntrega.AGUARDANDO_ENTREGADOR).ifPresent(entrega ->
                entregadorRepository.findFirstByDisponivelTrueOrderByIdAsc().ifPresent(entregador -> {
                    entregador.setDisponivel(false);
                    entregadorRepository.save(entregador);
                    entrega.setEntregadorId(entregador.getId());
                    entrega.setStatus(StatusEntrega.ATRIBUIDA);
                    entregaRepository.save(entrega);
                }));
    }

    // ---------- API ----------

    @Transactional
    public EntregadorResponse cadastrarEntregador(EntregadorRequest request) {
        if (entregadorRepository.existsByUsuarioId(request.usuarioId())) {
            throw new EntregadorJaCadastradoException(request.usuarioId());
        }
        Entregador entregador = new Entregador();
        entregador.setUsuarioId(request.usuarioId());
        entregador.setNome(request.nome());
        entregador.setDisponivel(true);
        Entregador salvo = entregadorRepository.save(entregador);
        atribuirPendente();
        return paraResponse(salvo);
    }

    public List<EntregadorResponse> listarEntregadores() {
        return entregadorRepository.findAll().stream().map(this::paraResponse).toList();
    }

    public List<EntregaResponse> listarEntregas() {
        return entregaRepository.findAll().stream().map(this::paraResponse).toList();
    }

    public List<EntregaResponse> minhasEntregas(Long usuarioId) {
        Entregador entregador = entregadorRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new EntregadorNaoEncontradoException(usuarioId));
        return entregaRepository.findByEntregadorId(entregador.getId()).stream().map(this::paraResponse).toList();
    }

    public EntregaResponse buscarPorPedido(Long pedidoId) {
        return entregaRepository.findByPedidoId(pedidoId).map(this::paraResponse)
                .orElseThrow(() -> new EntregaNaoEncontradaException(pedidoId));
    }

    private EntregadorResponse paraResponse(Entregador e) {
        return new EntregadorResponse(e.getId(), e.getUsuarioId(), e.getNome(), e.isDisponivel());
    }

    private EntregaResponse paraResponse(Entrega e) {
        return new EntregaResponse(e.getId(), e.getPedidoId(), e.getEntregadorId(), e.getStatus(), e.getCriadaEm());
    }
}
