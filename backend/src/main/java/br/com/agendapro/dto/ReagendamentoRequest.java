package br.com.agendapro.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReagendamentoRequest(
        @NotNull(message = "Informe o novo horário.") LocalDateTime inicio
) {
}
