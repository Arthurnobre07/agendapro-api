package br.com.agendapro.dto;

import jakarta.validation.constraints.Size;

public record ProfissionalRequest(
        @Size(max = 500) String bio,
        @Size(max = 120) String especialidade
) {
}
