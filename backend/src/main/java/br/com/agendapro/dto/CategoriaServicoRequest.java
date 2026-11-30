package br.com.agendapro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaServicoRequest(
        @NotBlank @Size(max = 100) String nome,
        @Size(max = 300) String descricao
) {
}
