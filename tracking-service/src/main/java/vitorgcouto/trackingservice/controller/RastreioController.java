package vitorgcouto.trackingservice.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vitorgcouto.trackingservice.dto.EventoRastreioResponse;
import vitorgcouto.trackingservice.security.AuthUtil;
import vitorgcouto.trackingservice.service.RastreioService;

import java.util.List;

@RestController
@RequestMapping("/rastreio")
public class RastreioController {

    private final RastreioService service;

    public RastreioController(RastreioService service) {
        this.service = service;
    }

    /** Qualquer usuário logado; CLIENTE só enxerga os próprios pedidos. */
    @GetMapping("/{pedidoId}")
    public List<EventoRastreioResponse> historico(@PathVariable Long pedidoId, Authentication auth) {
        return service.historico(pedidoId, AuthUtil.userId(auth), AuthUtil.temRole(auth, "CLIENTE"));
    }
}
