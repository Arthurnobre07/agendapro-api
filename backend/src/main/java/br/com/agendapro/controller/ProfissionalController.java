package br.com.agendapro.controller;

import br.com.agendapro.dto.ProfissionalRequest;
import br.com.agendapro.dto.ProfissionalResponse;
import br.com.agendapro.dto.VinculoResponse;
import br.com.agendapro.service.ProfissionalService;
import br.com.agendapro.service.VinculoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/profissionais")
public class ProfissionalController {

    private final ProfissionalService profissionalService;
    private final VinculoService vinculoService;

    public ProfissionalController(ProfissionalService profissionalService, VinculoService vinculoService) {
        this.profissionalService = profissionalService;
        this.vinculoService = vinculoService;
    }

    @PostMapping("/me")
    public ResponseEntity<ProfissionalResponse> cadastrarMeuPerfil(
            @Valid @RequestBody ProfissionalRequest request) {
        ProfissionalResponse response = profissionalService.cadastrarMeuPerfil(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .replacePath("/api/profissionais/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<ProfissionalResponse> meuPerfil() {
        return ResponseEntity.ok(profissionalService.meuPerfil());
    }

    @PutMapping("/me")
    public ResponseEntity<ProfissionalResponse> atualizarMeuPerfil(
            @Valid @RequestBody ProfissionalRequest request) {
        return ResponseEntity.ok(profissionalService.atualizarMeuPerfil(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfissionalResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(profissionalService.buscar(id));
    }

    @GetMapping("/me/convites")
    public ResponseEntity<List<VinculoResponse>> listarMeusConvites() {
        return ResponseEntity.ok(vinculoService.listarMeusConvites());
    }

    @GetMapping("/me/vinculos")
    public ResponseEntity<List<VinculoResponse>> listarMeusVinculosAtivos() {
        return ResponseEntity.ok(vinculoService.listarMeusVinculosAtivos());
    }
}
