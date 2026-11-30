package br.com.agendapro.dto;

import br.com.agendapro.entity.DiaSemana;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record DisponibilidadeRequest(
        @NotNull DiaSemana diaSemana,
        @NotNull LocalTime horaInicio,
        @NotNull LocalTime horaFim,
        Boolean ativo
) {
}
