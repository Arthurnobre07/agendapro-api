package br.com.agendapro.dto;

import br.com.agendapro.entity.Avaliacao;

import java.time.LocalDateTime;

public record AvaliacaoResponse(
        Long id,
        Long agendamentoId,
        Integer nota,
        String comentario,
        String clienteNome,
        String servicoNome,
        String profissionalNome,
        LocalDateTime criadoEm
) {
    public static AvaliacaoResponse from(Avaliacao av) {
        var a = av.getAgendamento();
        // A lista é pública: mostra só o primeiro nome do cliente.
        String primeiroNome = a.getCliente().getNome().trim().split("\\s+")[0];
        return new AvaliacaoResponse(
                av.getId(),
                a.getId(),
                av.getNota(),
                av.getComentario(),
                primeiroNome,
                a.getOferta().getServico().getNome(),
                a.getOferta().getVinculo().getProfissional().getUsuario().getNome(),
                av.getCriadoEm()
        );
    }
}
