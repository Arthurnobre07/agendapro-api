package br.com.agendapro.dto;

import br.com.agendapro.entity.BloqueioHorario;

import java.time.LocalDateTime;

public record BloqueioHorarioResponse(
        Long id,
        Long vinculoId,
        LocalDateTime inicio,
        LocalDateTime fim,
        String motivo,
        LocalDateTime criadoEm
) {
    public static BloqueioHorarioResponse from(BloqueioHorario b) {
        return new BloqueioHorarioResponse(
                b.getId(),
                b.getVinculo().getId(),
                b.getInicio(),
                b.getFim(),
                b.getMotivo(),
                b.getCriadoEm()
        );
    }
}
