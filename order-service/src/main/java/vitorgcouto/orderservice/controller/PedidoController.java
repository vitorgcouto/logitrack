package vitorgcouto.orderservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import vitorgcouto.orderservice.dto.PedidoRequest;
import vitorgcouto.orderservice.dto.PedidoResponse;
import vitorgcouto.orderservice.dto.StatusRequest;
import vitorgcouto.orderservice.security.AuthUtil;
import vitorgcouto.orderservice.service.PedidoService;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody PedidoRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(request, AuthUtil.userId(auth)));
    }

    @GetMapping("/meus")
    @PreAuthorize("hasRole('CLIENTE')")
    public List<PedidoResponse> meus(Authentication auth) {
        return service.listarDoUsuario(AuthUtil.userId(auth));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PedidoResponse> todos() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    public PedidoResponse buscar(@PathVariable Long id, Authentication auth) {
        return service.buscar(id, AuthUtil.userId(auth), AuthUtil.temRole(auth, "CLIENTE"));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ENTREGADOR','ADMIN')")
    public PedidoResponse mudarStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return service.mudarStatus(id, request.status());
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN')")
    public PedidoResponse cancelar(@PathVariable Long id, Authentication auth) {
        return service.cancelar(id, AuthUtil.userId(auth), AuthUtil.temRole(auth, "ADMIN"));
    }
}
