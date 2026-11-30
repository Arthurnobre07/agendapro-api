package br.com.agendapro.controller;

import br.com.agendapro.dto.ServicoRequest;
import br.com.agendapro.dto.ServicoResponse;
import br.com.agendapro.service.ServicoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ServicoController {

    private final ServicoService servicoService;

    public ServicoController(ServicoService servicoService) {
        this.servicoService = servicoService;
    }

    @PostMapping("/estabelecimentos/{id}/servicos")
    public ResponseEntity<ServicoResponse> criar(
            @PathVariable Long id,
            @Valid @RequestBody ServicoRequest request) {
        ServicoResponse response = servicoService.criar(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/servicos/{servicoId}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/estabelecimentos/{id}/servicos")
    public ResponseEntity<List<ServicoResponse>> listar(
            @PathVariable Long id,
            @RequestParam(required = false) Long categoriaId) {
        return ResponseEntity.ok(servicoService.listar(id, categoriaId));
    }

    @GetMapping("/servicos/{id}")
    public ResponseEntity<ServicoResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(servicoService.buscar(id));
    }

    @PutMapping("/servicos/{id}")
    public ResponseEntity<ServicoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ServicoRequest request) {
        return ResponseEntity.ok(servicoService.atualizar(id, request));
    }

    @DeleteMapping("/servicos/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        servicoService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
