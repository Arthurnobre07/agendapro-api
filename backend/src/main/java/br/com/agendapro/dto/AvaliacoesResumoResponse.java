package br.com.agendapro.dto;

import org.springframework.data.domain.Page;

public record AvaliacoesResumoResponse(
        Double media,
        Page<AvaliacaoResponse> avaliacoes
) {
}
