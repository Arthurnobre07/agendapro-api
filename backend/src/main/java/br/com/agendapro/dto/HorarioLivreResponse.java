package br.com.agendapro.dto;

import java.time.LocalDateTime;
import java.util.List;

public record HorarioLivreResponse(
        Long profissionalServicoId,
        Integer duracaoMinutos,
        List<LocalDateTime> horarios
) {
}
