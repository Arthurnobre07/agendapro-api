package br.com.agendapro.dto;

import br.com.agendapro.entity.Agendamento;
import br.com.agendapro.entity.StatusAgendamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AgendamentoResponse(
        Long id,
        StatusAgendamento status,
        LocalDateTime inicio,
        LocalDateTime fim,
        Integer duracaoMinutos,
        BigDecimal preco,
        String observacao,
        String motivoCancelamento,
        Long clienteId,
        String clienteNome,
        String clienteTelefone,
        Long profissionalServicoId,
        String servicoNome,
        Long profissionalId,
        String profissionalNome,
        Long estabelecimentoId,
        String estabelecimentoNome,
        boolean avaliado
) {
    public static AgendamentoResponse from(Agendamento a, boolean avaliado) {
        var oferta = a.getOferta();
        var vinculo = oferta.getVinculo();
        return new AgendamentoResponse(
                a.getId(),
                a.getStatus(),
                a.getInicio(),
                a.getFim(),
                a.getDuracaoMinutos(),
                a.getPreco(),
                a.getObservacao(),
                a.getMotivoCancelamento(),
                a.getCliente().getId(),
                a.getCliente().getNome(),
                a.getCliente().getTelefone(),
                oferta.getId(),
                oferta.getServico().getNome(),
                vinculo.getProfissional().getId(),
                vinculo.getProfissional().getUsuario().getNome(),
                vinculo.getEstabelecimento().getId(),
                vinculo.getEstabelecimento().getNome(),
                avaliado
        );
    }
}
