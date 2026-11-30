package br.com.agendapro.dto;

import java.time.LocalDateTime;

public record ClienteResumoResponse(
        Long id,
        String nome,
        String email,
        String telefone,
        Long totalAgendamentos,
        LocalDateTime ultimoAgendamento
) {
}
