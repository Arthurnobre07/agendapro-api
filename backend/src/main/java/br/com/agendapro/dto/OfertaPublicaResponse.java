package br.com.agendapro.dto;

import br.com.agendapro.entity.ProfissionalServico;

import java.math.BigDecimal;

/** Dados que o cliente precisa para escolher o profissional. */
public record OfertaPublicaResponse(
        Long profissionalServicoId,
        Long profissionalId,
        String profissionalNome,
        String especialidade,
        BigDecimal preco,
        Integer duracaoMinutos
) {
    public static OfertaPublicaResponse from(ProfissionalServico ps) {
        var profissional = ps.getVinculo().getProfissional();
        return new OfertaPublicaResponse(
                ps.getId(),
                profissional.getId(),
                profissional.getUsuario().getNome(),
                profissional.getEspecialidade(),
                ps.getPrecoEfetivo(),
                ps.getDuracaoEfetivaMinutos()
        );
    }
}
