package br.com.agendapro.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProfissionalServicoRequest(
        @NotNull Long servicoId,
        @DecimalMin("0.0") BigDecimal precoPersonalizado,
        @Min(1) Integer duracaoPersonalizadaMinutos
) {
}
