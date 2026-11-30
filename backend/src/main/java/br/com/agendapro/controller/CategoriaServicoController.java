package br.com.agendapro.controller;

import br.com.agendapro.dto.CategoriaServicoRequest;
import br.com.agendapro.dto.CategoriaServicoResponse;
import br.com.agendapro.service.CategoriaServicoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CategoriaServicoController {

    private final CategoriaServicoService categoriaServicoService;

    public CategoriaServicoController(CategoriaServicoService categoriaServicoService) {
        this.categoriaServicoService = categoriaServicoService;
    }

    @PostMapping("/estabelecimentos/{id}/categorias")
    public ResponseEntity<CategoriaServicoResponse> criar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaServicoRequest request) {
        CategoriaServicoResponse response = categoriaServicoService.criar(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/categorias/{categoriaId}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/estabelecimentos/{id}/categorias")
    public ResponseEntity<List<CategoriaServicoResponse>> listar(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaServicoService.listar(id));
    }

    @PutMapping("/categorias/{id}")
    public ResponseEntity<CategoriaServicoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaServicoRequest request) {
        return ResponseEntity.ok(categoriaServicoService.atualizar(id, request));
    }

    @DeleteMapping("/categorias/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        categoriaServicoService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
