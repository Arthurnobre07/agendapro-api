package br.com.agendapro.dto;

import br.com.agendapro.entity.CategoriaServico;

import java.time.LocalDateTime;

public record CategoriaServicoResponse(
        Long id,
        Long estabelecimentoId,
        String nome,
        String descricao,
        Boolean ativo,
        LocalDateTime criadoEm
) {
    public static CategoriaServicoResponse from(CategoriaServico c) {
        return new CategoriaServicoResponse(
                c.getId(),
                c.getEstabelecimento().getId(),
                c.getNome(),
                c.getDescricao(),
                c.getAtivo(),
                c.getCriadoEm()
        );
    }
}
