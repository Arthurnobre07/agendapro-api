package br.com.agendapro.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

public record ProfissionalServicoUpdateRequest(
        @DecimalMin("0.0") BigDecimal precoPersonalizado,
        @Min(1) Integer duracaoPersonalizadaMinutos,
        Boolean ativo
) {
}
