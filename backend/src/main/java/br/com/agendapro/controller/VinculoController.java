package br.com.agendapro.controller;

import br.com.agendapro.dto.BloqueioHorarioRequest;
import br.com.agendapro.dto.BloqueioHorarioResponse;
import br.com.agendapro.dto.ConviteRequest;
import br.com.agendapro.dto.DisponibilidadeRequest;
import br.com.agendapro.dto.DisponibilidadeResponse;
import br.com.agendapro.dto.ProfissionalServicoRequest;
import br.com.agendapro.dto.ProfissionalServicoResponse;
import br.com.agendapro.dto.VinculoResponse;
import br.com.agendapro.service.BloqueioHorarioService;
import br.com.agendapro.service.DisponibilidadeService;
import br.com.agendapro.service.ProfissionalServicoService;
import br.com.agendapro.service.VinculoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class VinculoController {

    private final VinculoService vinculoService;
    private final ProfissionalServicoService profissionalServicoService;
    private final DisponibilidadeService disponibilidadeService;
    private final BloqueioHorarioService bloqueioHorarioService;

    public VinculoController(
            VinculoService vinculoService,
            ProfissionalServicoService profissionalServicoService,
            DisponibilidadeService disponibilidadeService,
            BloqueioHorarioService bloqueioHorarioService) {
        this.vinculoService = vinculoService;
        this.profissionalServicoService = profissionalServicoService;
        this.disponibilidadeService = disponibilidadeService;
        this.bloqueioHorarioService = bloqueioHorarioService;
    }

    @PostMapping("/estabelecimentos/{id}/convites")
    public ResponseEntity<VinculoResponse> convidar(
            @PathVariable Long id,
            @Valid @RequestBody ConviteRequest request) {
        VinculoResponse response = vinculoService.convidar(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/vinculos/{vinculoId}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PostMapping("/estabelecimentos/{id}/solicitacoes")
    public ResponseEntity<VinculoResponse> solicitar(@PathVariable Long id) {
        VinculoResponse response = vinculoService.solicitar(id);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/vinculos/{vinculoId}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/estabelecimentos/{id}/solicitacoes")
    public ResponseEntity<List<VinculoResponse>> listarSolicitacoes(@PathVariable Long id) {
        return ResponseEntity.ok(vinculoService.listarSolicitacoes(id));
    }

    @GetMapping("/estabelecimentos/{id}/profissionais")
    public ResponseEntity<List<VinculoResponse>> listarProfissionaisAtivos(@PathVariable Long id) {
        return ResponseEntity.ok(vinculoService.listarAtivosDoEstabelecimento(id));
    }

    @PatchMapping("/vinculos/{id}/aceitar")
    public ResponseEntity<VinculoResponse> aceitar(@PathVariable Long id) {
        return ResponseEntity.ok(vinculoService.aceitar(id));
    }

    @PatchMapping("/vinculos/{id}/recusar")
    public ResponseEntity<VinculoResponse> recusar(@PathVariable Long id) {
        return ResponseEntity.ok(vinculoService.recusar(id));
    }

    @PatchMapping("/vinculos/{id}/aprovar")
    public ResponseEntity<VinculoResponse> aprovar(@PathVariable Long id) {
        return ResponseEntity.ok(vinculoService.aprovar(id));
    }

    @PatchMapping("/vinculos/{id}/recusar-solicitacao")
    public ResponseEntity<VinculoResponse> recusarSolicitacao(@PathVariable Long id) {
        return ResponseEntity.ok(vinculoService.recusarSolicitacao(id));
    }

    @PatchMapping("/vinculos/{id}/encerrar")
    public ResponseEntity<VinculoResponse> encerrar(@PathVariable Long id) {
        return ResponseEntity.ok(vinculoService.encerrar(id));
    }

    @PostMapping("/vinculos/{id}/servicos")
    public ResponseEntity<ProfissionalServicoResponse> associarServico(
            @PathVariable Long id,
            @Valid @RequestBody ProfissionalServicoRequest request) {
        ProfissionalServicoResponse response = profissionalServicoService.associar(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/profissional-servicos/{psId}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/vinculos/{id}/servicos")
    public ResponseEntity<List<ProfissionalServicoResponse>> listarServicosDoVinculo(@PathVariable Long id) {
        return ResponseEntity.ok(profissionalServicoService.listarPorVinculo(id));
    }

    @PostMapping("/vinculos/{id}/disponibilidades")
    public ResponseEntity<DisponibilidadeResponse> criarDisponibilidade(
            @PathVariable Long id,
            @Valid @RequestBody DisponibilidadeRequest request) {
        DisponibilidadeResponse response = disponibilidadeService.criar(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/disponibilidades/{dispId}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/vinculos/{id}/disponibilidades")
    public ResponseEntity<List<DisponibilidadeResponse>> listarDisponibilidades(@PathVariable Long id) {
        return ResponseEntity.ok(disponibilidadeService.listar(id));
    }

    @PostMapping("/vinculos/{id}/bloqueios")
    public ResponseEntity<BloqueioHorarioResponse> criarBloqueio(
            @PathVariable Long id,
            @Valid @RequestBody BloqueioHorarioRequest request) {
        BloqueioHorarioResponse response = bloqueioHorarioService.criar(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/bloqueios/{bloqueioId}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/vinculos/{id}/bloqueios")
    public ResponseEntity<List<BloqueioHorarioResponse>> listarBloqueios(@PathVariable Long id) {
        return ResponseEntity.ok(bloqueioHorarioService.listar(id));
    }
}
