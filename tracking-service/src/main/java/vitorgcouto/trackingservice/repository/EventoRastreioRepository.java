package vitorgcouto.trackingservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import vitorgcouto.trackingservice.document.EventoRastreio;

import java.util.List;

public interface EventoRastreioRepository extends MongoRepository<EventoRastreio, String> {
    List<EventoRastreio> findByPedidoIdOrderByOcorridoEmAsc(Long pedidoId);
}
