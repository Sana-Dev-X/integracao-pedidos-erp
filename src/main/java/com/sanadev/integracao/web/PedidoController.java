package com.sanadev.integracao.web;
import com.sanadev.integracao.domain.EventoIntegracao;
import com.sanadev.integracao.service.PedidoService;
import com.sanadev.integracao.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/pedidos")
public class PedidoController {
    private final PedidoService service;
    public PedidoController(PedidoService service) { this.service = service; }
    @GetMapping public List<PedidoResponse> listar() { return service.listar(); }
    @GetMapping("/{id}") public PedidoResponse buscar(@PathVariable Long id) { return service.buscar(id); }
    @PostMapping public PedidoResponse receber(@Valid @RequestBody PedidoRequest request) { return service.receber(request); }
    @PostMapping("/{id}/reprocessar") public PedidoResponse reprocessar(@PathVariable Long id) { return service.reprocessar(id); }
    @GetMapping("/{id}/eventos") public List<EventoIntegracao> historico(@PathVariable Long id) { return service.historico(id); }
}
