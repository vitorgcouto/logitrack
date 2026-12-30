package vitorgcouto.trackingservice.dto;

import java.time.LocalDateTime;

public record EventoRastreioResponse(String status, String descricao, LocalDateTime ocorridoEm) {
}
