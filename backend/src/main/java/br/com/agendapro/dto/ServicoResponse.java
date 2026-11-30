package br.com.agendapro.dto;

import br.com.agendapro.entity.Servico;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServicoResponse(
        Long id,
        Long estabelecimentoId,
        Long categoriaId,
        String categoriaNome,
        String nome,
        String descricao,
        BigDecimal preco,
        Integer duracaoMinutos,
        Boolean ativo,
        LocalDateTime criadoEm
) {
    public static ServicoResponse from(Servico s) {
        return new ServicoResponse(
                s.getId(),
                s.getEstabelecimento().getId(),
                s.getCategoria().getId(),
                s.getCategoria().getNome(),
                s.getNome(),
                s.getDescricao(),
                s.getPreco(),
                s.getDuracaoMinutos(),
                s.getAtivo(),
                s.getCriadoEm()
        );
    }
}
