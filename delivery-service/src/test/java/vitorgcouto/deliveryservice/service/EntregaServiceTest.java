package vitorgcouto.deliveryservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vitorgcouto.deliveryservice.dto.EntregadorRequest;
import vitorgcouto.deliveryservice.entity.Entrega;
import vitorgcouto.deliveryservice.entity.Entregador;
import vitorgcouto.deliveryservice.entity.StatusEntrega;
import vitorgcouto.deliveryservice.event.OrderCreatedEvent;
import vitorgcouto.deliveryservice.event.OrderStatusChangedEvent;
import vitorgcouto.deliveryservice.exception.EntregadorJaCadastradoException;
import vitorgcouto.deliveryservice.repository.EntregaRepository;
import vitorgcouto.deliveryservice.repository.EntregadorRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntregaServiceTest {

    @Mock
    private EntregaRepository entregaRepository;
    @Mock
    private EntregadorRepository entregadorRepository;
    @InjectMocks
    private EntregaService service;

    private OrderCreatedEvent eventoCriado(Long pedidoId) {
        return new OrderCreatedEvent(pedidoId, 7L, "Notebook", "Rua A, 10", "2026-12-28T10:00:00");
    }

    @Test
    void atribuir_comEntregadorDisponivel_atribuiEMarcaIndisponivel() {
        Entregador entregador = new Entregador();
        entregador.setId(3L);
        entregador.setDisponivel(true);
        when(entregaRepository.findByPedidoId(1L)).thenReturn(Optional.empty());
        when(entregadorRepository.findFirstByDisponivelTrueOrderByIdAsc()).thenReturn(Optional.of(entregador));

        service.atribuir(eventoCriado(1L));

        ArgumentCaptor<Entrega> captor = ArgumentCaptor.forClass(Entrega.class);
        verify(entregaRepository).save(captor.capture());
        assertEquals(StatusEntrega.ATRIBUIDA, captor.getValue().getStatus());
        assertEquals(3L, captor.getValue().getEntregadorId());
        assertFalse(entregador.isDisponivel());
    }

    @Test
    void atribuir_semEntregador_ficaAguardando() {
        when(entregaRepository.findByPedidoId(1L)).thenReturn(Optional.empty());
        when(entregadorRepository.findFirstByDisponivelTrueOrderByIdAsc()).thenReturn(Optional.empty());

        service.atribuir(eventoCriado(1L));

        ArgumentCaptor<Entrega> captor = ArgumentCaptor.forClass(Entrega.class);
        verify(entregaRepository).save(captor.capture());
        assertEquals(StatusEntrega.AGUARDANDO_ENTREGADOR, captor.getValue().getStatus());
        assertNull(captor.getValue().getEntregadorId());
    }

    @Test
    void atribuir_eventoRepetido_naoCriaEntregaDuplicada() {
        when(entregaRepository.findByPedidoId(1L)).thenReturn(Optional.of(new Entrega()));

        service.atribuir(eventoCriado(1L));

        verify(entregaRepository, never()).save(any());
    }

    @Test
    void atualizarPorStatus_entregue_concluiELiberaEntregador() {
        Entrega entrega = new Entrega();
        entrega.setPedidoId(1L);
        entrega.setEntregadorId(3L);
        entrega.setStatus(StatusEntrega.ATRIBUIDA);
        Entregador entregador = new Entregador();
        entregador.setId(3L);
        entregador.setDisponivel(false);
        when(entregaRepository.findByPedidoId(1L)).thenReturn(Optional.of(entrega));
        when(entregadorRepository.findById(3L)).thenReturn(Optional.of(entregador));
        when(entregaRepository.findFirstByStatusOrderByIdAsc(StatusEntrega.AGUARDANDO_ENTREGADOR))
                .thenReturn(Optional.empty());

        service.atualizarPorStatus(new OrderStatusChangedEvent(1L, 7L, "ENTREGUE", "2026-12-28T11:00:00"));

        assertEquals(StatusEntrega.CONCLUIDA, entrega.getStatus());
        assertTrue(entregador.isDisponivel());
    }

    @Test
    void atualizarPorStatus_statusIntermediario_naoFazNada() {
        service.atualizarPorStatus(new OrderStatusChangedEvent(1L, 7L, "EM_ROTA", "2026-12-28T11:00:00"));

        verifyNoInteractions(entregaRepository, entregadorRepository);
    }

    @Test
    void cadastrarEntregador_usuarioJaCadastrado_lancaExcecao() {
        when(entregadorRepository.existsByUsuarioId(9L)).thenReturn(true);

        assertThrows(EntregadorJaCadastradoException.class,
                () -> service.cadastrarEntregador(new EntregadorRequest(9L, "João")));
        verify(entregadorRepository, never()).save(any());
    }
}
