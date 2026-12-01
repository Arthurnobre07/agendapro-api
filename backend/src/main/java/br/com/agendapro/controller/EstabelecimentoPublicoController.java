
package br.com.agendapro.controller;

import br.com.agendapro.dto.EstabelecimentoResponse;
import br.com.agendapro.service.EstabelecimentoService;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/estabelecimentos")
public class EstabelecimentoPublicoController {

    private final EstabelecimentoService service;

    public EstabelecimentoPublicoController(
            EstabelecimentoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(required = false) String nome,
            @PageableDefault(size = 20, sort = "nome")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.listar(nome, pageable)
                        .map(EstabelecimentoResponse::from)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstabelecimentoResponse> buscar(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                EstabelecimentoResponse.from(
                        service.buscarPublico(id)
                )
        );
    }
}
