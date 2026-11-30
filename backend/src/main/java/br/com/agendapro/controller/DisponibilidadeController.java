package br.com.agendapro.controller;

import br.com.agendapro.dto.DisponibilidadeRequest;
import br.com.agendapro.dto.DisponibilidadeResponse;
import br.com.agendapro.dto.HorarioLivreResponse;
import br.com.agendapro.dto.ProfissionalServicoResponse;
import br.com.agendapro.dto.ProfissionalServicoUpdateRequest;
import br.com.agendapro.service.DisponibilidadeService;
import br.com.agendapro.service.ProfissionalServicoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
public class DisponibilidadeController {

    private final DisponibilidadeService disponibilidadeService;
    private final ProfissionalServicoService profissionalServicoService;

    public DisponibilidadeController(
            DisponibilidadeService disponibilidadeService,
            ProfissionalServicoService profissionalServicoService) {
        this.disponibilidadeService = disponibilidadeService;
        this.profissionalServicoService = profissionalServicoService;
    }

    @PutMapping("/disponibilidades/{id}")
    public ResponseEntity<DisponibilidadeResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody DisponibilidadeRequest request) {
        return ResponseEntity.ok(disponibilidadeService.atualizar(id, request));
    }

    @DeleteMapping("/disponibilidades/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        disponibilidadeService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/profissional-servicos/{id}")
    public ResponseEntity<ProfissionalServicoResponse> atualizarOferta(
            @PathVariable Long id,
            @Valid @RequestBody ProfissionalServicoUpdateRequest request) {
        return ResponseEntity.ok(profissionalServicoService.atualizar(id, request));
    }

    @GetMapping("/profissional-servicos/{id}/horarios-livres")
    public ResponseEntity<HorarioLivreResponse> horariosLivres(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(disponibilidadeService.horariosLivres(id, data));
    }
}
