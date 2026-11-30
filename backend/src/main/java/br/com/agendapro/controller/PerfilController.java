package br.com.agendapro.controller;

import br.com.agendapro.dto.PerfilUpdateRequest;
import br.com.agendapro.dto.UsuarioResponse;
import br.com.agendapro.service.PerfilService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/me")
public class PerfilController {

    private final PerfilService service;

    public PerfilController(PerfilService service) {
        this.service = service;
    }

    @GetMapping
    public UsuarioResponse meuPerfil() {
        return service.meuPerfil();
    }

    @PatchMapping
    public UsuarioResponse atualizar(@Valid @RequestBody PerfilUpdateRequest request) {
        return service.atualizar(request);
    }
}
