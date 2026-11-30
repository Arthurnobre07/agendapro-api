package br.com.agendapro.controller;

import br.com.agendapro.dto.OfertaPublicaResponse;
import br.com.agendapro.service.OfertaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OfertaController {

    private final OfertaService service;

    public OfertaController(OfertaService service) {
        this.service = service;
    }

    @GetMapping("/servicos/{id}/profissionais")
    public List<OfertaPublicaResponse> profissionaisDoServico(@PathVariable Long id) {
        return service.doServico(id);
    }
}
