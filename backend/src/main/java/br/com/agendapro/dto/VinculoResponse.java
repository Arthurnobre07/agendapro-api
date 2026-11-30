package br.com.agendapro.dto;

import br.com.agendapro.entity.OrigemVinculo;
import br.com.agendapro.entity.ProfissionalEstabelecimento;
import br.com.agendapro.entity.StatusVinculo;

import java.time.LocalDateTime;

public record VinculoResponse(
        Long id,
        Long profissionalId,
        String profissionalNome,
        String profissionalEmail,
        Long estabelecimentoId,
        String estabelecimentoNome,
        OrigemVinculo origem,
        StatusVinculo status,
        Long criadoPorId,
        LocalDateTime criadoEm,
        LocalDateTime respondidoEm,
        LocalDateTime expiraEm
) {
    public static VinculoResponse from(ProfissionalEstabelecimento v) {
        return new VinculoResponse(
                v.getId(),
                v.getProfissional().getId(),
                v.getProfissional().getUsuario().getNome(),
                v.getProfissional().getUsuario().getEmail(),
                v.getEstabelecimento().getId(),
                v.getEstabelecimento().getNome(),
                v.getOrigem(),
                v.getStatus(),
                v.getCriadoPor().getId(),
                v.getCriadoEm(),
                v.getRespondidoEm(),
                v.getExpiraEm()
        );
    }
}
