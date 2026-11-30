package br.com.agendapro.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AgendamentoRequest(
        @NotNull(message = "Informe o serviço e o profissional.") Long profissionalServicoId,
        @NotNull(message = "Informe o horário.") LocalDateTime inicio,
        @Size(max = 500, message = "A observação deve ter no máximo 500 caracteres.") String observacao
) {
}
