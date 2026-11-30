package br.com.agendapro.dto;

import br.com.agendapro.entity.Profissional;

import java.time.LocalDateTime;

public record ProfissionalResponse(
        Long id,
        Long usuarioId,
        String nome,
        String email,
        String bio,
        String especialidade,
        Boolean ativo,
        LocalDateTime criadoEm
) {
    public static ProfissionalResponse from(Profissional p) {
        return new ProfissionalResponse(
                p.getId(),
                p.getUsuario().getId(),
                p.getUsuario().getNome(),
                p.getUsuario().getEmail(),
                p.getBio(),
                p.getEspecialidade(),
                p.getAtivo(),
                p.getCriadoEm()
        );
    }
}
