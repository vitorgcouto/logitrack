package vitorgcouto.deliveryservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vitorgcouto.deliveryservice.dto.EntregadorRequest;
import vitorgcouto.deliveryservice.dto.EntregadorResponse;
import vitorgcouto.deliveryservice.service.EntregaService;

import java.util.List;

@RestController
@RequestMapping("/entregadores")
@PreAuthorize("hasRole('ADMIN')")
public class EntregadorController {

    private final EntregaService service;

    public EntregadorController(EntregaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EntregadorResponse> cadastrar(@Valid @RequestBody EntregadorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrarEntregador(request));
    }

    @GetMapping
    public List<EntregadorResponse> listar() {
        return service.listarEntregadores();
    }
}
