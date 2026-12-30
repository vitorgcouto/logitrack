package vitorgcouto.orderservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vitorgcouto.orderservice.dto.PedidoRequest;
import vitorgcouto.orderservice.dto.PedidoResponse;
import vitorgcouto.orderservice.entity.Pedido;
import vitorgcouto.orderservice.entity.StatusPedido;
import vitorgcouto.orderservice.event.PedidoEventPublisher;
import vitorgcouto.orderservice.exception.PedidoNaoEncontradoException;
import vitorgcouto.orderservice.exception.TransicaoInvalidaException;
import vitorgcouto.orderservice.repository.PedidoRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository repository;
    @Mock
    private PedidoEventPublisher publisher;
    @InjectMocks
    private PedidoService service;

    private Pedido pedido(Long id, Long usuarioId, StatusPedido status) {
        Pedido p = new Pedido();
        p.setId(id);
        p.setUsuarioId(usuarioId);
        p.setProduto("Notebook");
        p.setEndereco("Rua A, 10");
        p.setStatus(status);
        p.setCriadaEm(LocalDateTime.now());
        return p;
    }

    @Test
    void criar_defineStatusCriadoEPublicaEvento() {
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        PedidoResponse resposta = service.criar(new PedidoRequest("Notebook", "Rua A, 10"), 7L);

        assertEquals(10L, resposta.id());
        assertEquals(StatusPedido.CRIADO, resposta.status());
        verify(publisher).pedidoCriado(any(Pedido.class));
    }

    @Test
    void buscar_clienteNaoDono_recebeNaoEncontrado() {
        when(repository.findById(1L)).thenReturn(Optional.of(pedido(1L, 7L, StatusPedido.CRIADO)));

        assertThrows(PedidoNaoEncontradoException.class, () -> service.buscar(1L, 99L, true));
    }

    @Test
    void buscar_admin_veQualquerPedido() {
        when(repository.findById(1L)).thenReturn(Optional.of(pedido(1L, 7L, StatusPedido.CRIADO)));

        assertEquals(1L, service.buscar(1L, 99L, false).id());
    }

    @Test
    void mudarStatus_transicaoValida_salvaEPublica() {
        when(repository.findById(1L)).thenReturn(Optional.of(pedido(1L, 7L, StatusPedido.CRIADO)));
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponse resposta = service.mudarStatus(1L, StatusPedido.COLETADO);

        assertEquals(StatusPedido.COLETADO, resposta.status());
        verify(publisher).statusAlterado(any(Pedido.class));
    }

    @Test
    void mudarStatus_pulandoEtapa_lancaTransicaoInvalida() {
        when(repository.findById(1L)).thenReturn(Optional.of(pedido(1L, 7L, StatusPedido.CRIADO)));

        assertThrows(TransicaoInvalidaException.class, () -> service.mudarStatus(1L, StatusPedido.ENTREGUE));
        verify(repository, never()).save(any());
        verifyNoInteractions(publisher);
    }

    @Test
    void cancelar_depoisDeColetado_lancaTransicaoInvalida() {
        when(repository.findById(1L)).thenReturn(Optional.of(pedido(1L, 7L, StatusPedido.COLETADO)));

        assertThrows(TransicaoInvalidaException.class, () -> service.cancelar(1L, 7L, false));
    }

    @Test
    void cancelar_pedidoDeOutroCliente_recebeNaoEncontrado() {
        when(repository.findById(1L)).thenReturn(Optional.of(pedido(1L, 7L, StatusPedido.CRIADO)));

        assertThrows(PedidoNaoEncontradoException.class, () -> service.cancelar(1L, 99L, false));
    }

    @Test
    void cancelar_clienteDonoEmCriado_cancela() {
        when(repository.findById(1L)).thenReturn(Optional.of(pedido(1L, 7L, StatusPedido.CRIADO)));
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(StatusPedido.CANCELADO, service.cancelar(1L, 7L, false).status());
    }

    @Test
    void enum_naoPermitePularNemSairDeEstadoFinal() {
        assertTrue(StatusPedido.CRIADO.podeIrPara(StatusPedido.COLETADO));
        assertFalse(StatusPedido.CRIADO.podeIrPara(StatusPedido.EM_ROTA));
        assertFalse(StatusPedido.ENTREGUE.podeIrPara(StatusPedido.CANCELADO));
        assertFalse(StatusPedido.CANCELADO.podeIrPara(StatusPedido.CRIADO));
    }
}
