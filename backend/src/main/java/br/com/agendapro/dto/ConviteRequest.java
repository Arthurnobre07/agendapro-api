package br.com.agendapro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record ConviteRequest(
        @NotBlank @Email String profissionalEmail,
        LocalDateTime expiraEm
) {
}
