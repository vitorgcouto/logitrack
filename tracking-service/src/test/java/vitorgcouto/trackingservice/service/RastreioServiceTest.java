package vitorgcouto.trackingservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vitorgcouto.trackingservice.document.EventoRastreio;
import vitorgcouto.trackingservice.dto.EventoRastreioResponse;
import vitorgcouto.trackingservice.event.OrderCreatedEvent;
import vitorgcouto.trackingservice.event.OrderStatusChangedEvent;
import vitorgcouto.trackingservice.exception.RastreioNaoEncontradoException;
import vitorgcouto.trackingservice.repository.EventoRastreioRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RastreioServiceTest {

    @Mock
    private EventoRastreioRepository repository;
    @InjectMocks
    private RastreioService service;

    @Test
    void registrarCriacao_salvaEventoCriado() {
        service.registrarCriacao(new OrderCreatedEvent(1L, 7L, "Notebook", "Rua A", "2026-12-28T10:00:00"));

        ArgumentCaptor<EventoRastreio> captor = ArgumentCaptor.forClass(EventoRastreio.class);
        verify(repository).save(captor.capture());
        assertEquals("CRIADO", captor.getValue().getStatus());
        assertEquals(7L, captor.getValue().getUsuarioId());
    }

    @Test
    void registrarStatus_salvaNovoStatus() {
        service.registrarStatus(new OrderStatusChangedEvent(1L, 7L, "EM_ROTA", "2026-12-28T11:00:00"));

        ArgumentCaptor<EventoRastreio> captor = ArgumentCaptor.forClass(EventoRastreio.class);
        verify(repository).save(captor.capture());
        assertEquals("EM_ROTA", captor.getValue().getStatus());
    }

    @Test
    void historico_donoDoPedido_devolveEventosEmOrdem() {
        EventoRastreio criado = new EventoRastreio(1L, 7L, "CRIADO", "Pedido criado", LocalDateTime.now());
        when(repository.findByPedidoIdOrderByOcorridoEmAsc(1L)).thenReturn(List.of(criado));

        List<EventoRastreioResponse> historico = service.historico(1L, 7L, true);

        assertEquals(1, historico.size());
        assertEquals("CRIADO", historico.get(0).status());
    }

    @Test
    void historico_clienteDeOutroPedido_recebeNaoEncontrado() {
        EventoRastreio criado = new EventoRastreio(1L, 7L, "CRIADO", "Pedido criado", LocalDateTime.now());
        when(repository.findByPedidoIdOrderByOcorridoEmAsc(1L)).thenReturn(List.of(criado));

        assertThrows(RastreioNaoEncontradoException.class, () -> service.historico(1L, 99L, true));
    }

    @Test
    void historico_adminVeQualquerPedido() {
        EventoRastreio criado = new EventoRastreio(1L, 7L, "CRIADO", "Pedido criado", LocalDateTime.now());
        when(repository.findByPedidoIdOrderByOcorridoEmAsc(1L)).thenReturn(List.of(criado));

        assertEquals(1, service.historico(1L, 99L, false).size());
    }

    @Test
    void historico_semEventos_lancaNaoEncontrado() {
        when(repository.findByPedidoIdOrderByOcorridoEmAsc(5L)).thenReturn(List.of());

        assertThrows(RastreioNaoEncontradoException.class, () -> service.historico(5L, 7L, false));
    }
}
