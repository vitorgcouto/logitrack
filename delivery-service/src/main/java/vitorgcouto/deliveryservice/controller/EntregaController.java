package vitorgcouto.deliveryservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vitorgcouto.deliveryservice.dto.EntregaResponse;
import vitorgcouto.deliveryservice.security.AuthUtil;
import vitorgcouto.deliveryservice.service.EntregaService;

import java.util.List;

@RestController
@RequestMapping("/entregas")
public class EntregaController {

    private final EntregaService service;

    public EntregaController(EntregaService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<EntregaResponse> listar() {
        return service.listarEntregas();
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('ENTREGADOR')")
    public List<EntregaResponse> minhas(Authentication auth) {
        return service.minhasEntregas(AuthUtil.userId(auth));
    }

    @GetMapping("/pedido/{pedidoId}")
    @PreAuthorize("hasAnyRole('ADMIN','ENTREGADOR')")
    public EntregaResponse porPedido(@PathVariable Long pedidoId) {
        return service.buscarPorPedido(pedidoId);
    }
}
