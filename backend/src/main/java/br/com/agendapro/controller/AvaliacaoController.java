package br.com.agendapro.controller;

import br.com.agendapro.dto.AvaliacaoRequest;
import br.com.agendapro.dto.AvaliacaoResponse;
import br.com.agendapro.dto.AvaliacoesResumoResponse;
import br.com.agendapro.service.AvaliacaoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AvaliacaoController {

    private final AvaliacaoService service;

    public AvaliacaoController(AvaliacaoService service) {
        this.service = service;
    }

    @PostMapping("/agendamentos/{id}/avaliacoes")
    public ResponseEntity<AvaliacaoResponse> avaliar(
            @PathVariable Long id,
            @Valid @RequestBody AvaliacaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.avaliar(id, request));
    }

    @GetMapping("/estabelecimentos/{id}/avaliacoes")
    public AvaliacoesResumoResponse doEstabelecimento(
            @PathVariable Long id,
            @PageableDefault(size = 10, sort = "criadoEm", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.doEstabelecimento(id, pageable);
    }
}
