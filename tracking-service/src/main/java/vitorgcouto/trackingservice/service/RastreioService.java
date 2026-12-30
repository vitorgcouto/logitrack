package vitorgcouto.trackingservice.service;

import org.springframework.stereotype.Service;
import vitorgcouto.trackingservice.document.EventoRastreio;
import vitorgcouto.trackingservice.dto.EventoRastreioResponse;
import vitorgcouto.trackingservice.event.OrderCreatedEvent;
import vitorgcouto.trackingservice.event.OrderStatusChangedEvent;
import vitorgcouto.trackingservice.exception.RastreioNaoEncontradoException;
import vitorgcouto.trackingservice.repository.EventoRastreioRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RastreioService {

    private final EventoRastreioRepository repository;

    public RastreioService(EventoRastreioRepository repository) {
        this.repository = repository;
    }

    public void registrarCriacao(OrderCreatedEvent e) {
        repository.save(new EventoRastreio(e.pedidoId(), e.usuarioId(), "CRIADO",
                "Pedido criado: " + e.produto(), LocalDateTime.parse(e.criadoEm())));
    }

    public void registrarStatus(OrderStatusChangedEvent e) {
        repository.save(new EventoRastreio(e.pedidoId(), e.usuarioId(), e.status(),
                "Status alterado para " + e.status(), LocalDateTime.parse(e.ocorridoEm())));
    }

    /** CLIENTE só vê o rastreio dos próprios pedidos (404 para os dos outros). */
    public List<EventoRastreioResponse> historico(Long pedidoId, Long usuarioId, boolean cliente) {
        List<EventoRastreio> eventos = repository.findByPedidoIdOrderByOcorridoEmAsc(pedidoId);
        if (eventos.isEmpty() || (cliente && !eventos.get(0).getUsuarioId().equals(usuarioId))) {
            throw new RastreioNaoEncontradoException(pedidoId);
        }
        return eventos.stream()
                .map(ev -> new EventoRastreioResponse(ev.getStatus(), ev.getDescricao(), ev.getOcorridoEm()))
                .toList();
    }
}
