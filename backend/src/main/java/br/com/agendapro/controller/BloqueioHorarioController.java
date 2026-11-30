package br.com.agendapro.controller;

import br.com.agendapro.dto.BloqueioHorarioRequest;
import br.com.agendapro.dto.BloqueioHorarioResponse;
import br.com.agendapro.service.BloqueioHorarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bloqueios")
public class BloqueioHorarioController {

    private final BloqueioHorarioService bloqueioHorarioService;

    public BloqueioHorarioController(BloqueioHorarioService bloqueioHorarioService) {
        this.bloqueioHorarioService = bloqueioHorarioService;
    }

    @PutMapping("/{id}")
    public ResponseEntity<BloqueioHorarioResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody BloqueioHorarioRequest request) {
        return ResponseEntity.ok(bloqueioHorarioService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        bloqueioHorarioService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
