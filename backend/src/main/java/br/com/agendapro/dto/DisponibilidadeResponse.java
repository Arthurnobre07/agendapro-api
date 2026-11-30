package br.com.agendapro.dto;

import br.com.agendapro.entity.DiaSemana;
import br.com.agendapro.entity.Disponibilidade;

import java.time.LocalTime;

public record DisponibilidadeResponse(
        Long id,
        Long vinculoId,
        DiaSemana diaSemana,
        LocalTime horaInicio,
        LocalTime horaFim,
        Boolean ativo
) {
    public static DisponibilidadeResponse from(Disponibilidade d) {
        return new DisponibilidadeResponse(
                d.getId(),
                d.getVinculo().getId(),
                d.getDiaSemana(),
                d.getHoraInicio(),
                d.getHoraFim(),
                d.getAtivo()
        );
    }
}
