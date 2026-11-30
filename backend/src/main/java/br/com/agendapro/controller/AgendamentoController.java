package br.com.agendapro.controller;

import br.com.agendapro.dto.AgendamentoRequest;
import br.com.agendapro.dto.AgendamentoResponse;
import br.com.agendapro.dto.CancelamentoRequest;
import br.com.agendapro.dto.ClienteResumoResponse;
import br.com.agendapro.dto.HorarioLivreResponse;
import br.com.agendapro.dto.ReagendamentoRequest;
import br.com.agendapro.entity.StatusAgendamento;
import br.com.agendapro.service.AgendamentoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @PostMapping("/agendamentos")
    public ResponseEntity<AgendamentoResponse> criar(@Valid @RequestBody AgendamentoRequest request) {
        AgendamentoResponse response = service.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/agendamentos/me")
    public Page<AgendamentoResponse> meus(
            @RequestParam(required = false) StatusAgendamento status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @PageableDefault(size = 20, sort = "inicio", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.meus(status, inicio, fim, pageable);
    }

    @GetMapping("/profissionais/me/agendamentos")
    public Page<AgendamentoResponse> doProfissional(
            @RequestParam(required = false) StatusAgendamento status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @PageableDefault(size = 20, sort = "inicio", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.doProfissional(status, inicio, fim, pageable);
    }

    @GetMapping("/estabelecimentos/{id}/agendamentos")
    public Page<AgendamentoResponse> doEstabelecimento(
            @PathVariable Long id,
            @RequestParam(required = false) StatusAgendamento status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @PageableDefault(size = 20, sort = "inicio", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.doEstabelecimento(id, status, inicio, fim, pageable);
    }

    @GetMapping("/estabelecimentos/{id}/clientes")
    public List<ClienteResumoResponse> clientes(@PathVariable Long id) {
        return service.clientesDoEstabelecimento(id);
    }

    @GetMapping("/agendamentos/{id}")
    public AgendamentoResponse detalhar(@PathVariable Long id) {
        return service.detalhar(id);
    }

    @GetMapping("/agendamentos/{id}/horarios-livres")
    public HorarioLivreResponse horariosParaReagendar(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.horariosParaReagendar(id, data);
    }

    @PatchMapping("/agendamentos/{id}/confirmar")
    public AgendamentoResponse confirmar(@PathVariable Long id) {
        return service.confirmar(id);
    }

    @PatchMapping("/agendamentos/{id}/cancelar")
    public AgendamentoResponse cancelar(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) CancelamentoRequest request) {
        return service.cancelar(id, request == null ? null : request.motivo());
    }

    @PatchMapping("/agendamentos/{id}/concluir")
    public AgendamentoResponse concluir(@PathVariable Long id) {
        return service.concluir(id);
    }

    @PatchMapping("/agendamentos/{id}/reagendar")
    public AgendamentoResponse reagendar(
            @PathVariable Long id,
            @Valid @RequestBody ReagendamentoRequest request) {
        return service.reagendar(id, request.inicio());
    }
}
