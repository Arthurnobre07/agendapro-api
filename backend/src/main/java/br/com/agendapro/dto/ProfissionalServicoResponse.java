package br.com.agendapro.dto;

import br.com.agendapro.entity.ProfissionalServico;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProfissionalServicoResponse(
        Long id,
        Long vinculoId,
        Long servicoId,
        String servicoNome,
        BigDecimal precoBase,
        Integer duracaoBaseMinutos,
        BigDecimal precoPersonalizado,
        Integer duracaoPersonalizadaMinutos,
        BigDecimal precoEfetivo,
        Integer duracaoEfetivaMinutos,
        Boolean ativo,
        LocalDateTime criadoEm
) {
    public static ProfissionalServicoResponse from(ProfissionalServico ps) {
        return new ProfissionalServicoResponse(
                ps.getId(),
                ps.getVinculo().getId(),
                ps.getServico().getId(),
                ps.getServico().getNome(),
                ps.getServico().getPreco(),
                ps.getServico().getDuracaoMinutos(),
                ps.getPrecoPersonalizado(),
                ps.getDuracaoPersonalizadaMinutos(),
                ps.getPrecoEfetivo(),
                ps.getDuracaoEfetivaMinutos(),
                ps.getAtivo(),
                ps.getCriadoEm()
        );
    }
}
