package br.com.agendapro.dto;

import jakarta.validation.constraints.Size;

/** Campos nulos permanecem como estão. */
public record PerfilUpdateRequest(
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.") String nome,
        @Size(max = 30, message = "O telefone deve ter no máximo 30 caracteres.") String telefone
) {
}
