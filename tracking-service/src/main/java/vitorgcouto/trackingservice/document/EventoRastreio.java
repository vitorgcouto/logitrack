package vitorgcouto.trackingservice.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("eventos_rastreio")
public class EventoRastreio {

    @Id
    private String id;
    @Indexed
    private Long pedidoId;
    private Long usuarioId;
    private String status;
    private String descricao;
    private LocalDateTime ocorridoEm;

    public EventoRastreio() {
    }

    public EventoRastreio(Long pedidoId, Long usuarioId, String status, String descricao, LocalDateTime ocorridoEm) {
        this.pedidoId = pedidoId;
        this.usuarioId = usuarioId;
        this.status = status;
        this.descricao = descricao;
        this.ocorridoEm = ocorridoEm;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Long getPedidoId() { return pedidoId; }
    public void setPedidoId(Long pedidoId) { this.pedidoId = pedidoId; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDateTime getOcorridoEm() { return ocorridoEm; }
    public void setOcorridoEm(LocalDateTime ocorridoEm) { this.ocorridoEm = ocorridoEm; }
}
