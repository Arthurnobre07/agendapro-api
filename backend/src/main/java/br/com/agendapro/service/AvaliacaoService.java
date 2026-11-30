package br.com.agendapro.service;

import br.com.agendapro.dto.AvaliacaoRequest;
import br.com.agendapro.dto.AvaliacaoResponse;
import br.com.agendapro.dto.AvaliacoesResumoResponse;
import br.com.agendapro.entity.Agendamento;
import br.com.agendapro.entity.Avaliacao;
import br.com.agendapro.exception.AcessoNegadoException;
import br.com.agendapro.exception.ConflitoNegocioException;
import br.com.agendapro.exception.RecursoNaoEncontradoException;
import br.com.agendapro.repository.AgendamentoRepository;
import br.com.agendapro.repository.AvaliacaoRepository;
import br.com.agendapro.security.UsuarioAutenticado;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final AutorizacaoEstabelecimentoService autorizacaoEstabelecimentoService;
    private final UsuarioAutenticado usuarioAutenticado;

    public AvaliacaoService(
            AvaliacaoRepository avaliacaoRepository,
            AgendamentoRepository agendamentoRepository,
            AutorizacaoEstabelecimentoService autorizacaoEstabelecimentoService,
            UsuarioAutenticado usuarioAutenticado) {
        this.avaliacaoRepository = avaliacaoRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.autorizacaoEstabelecimentoService = autorizacaoEstabelecimentoService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @Transactional
    public AvaliacaoResponse avaliar(Long agendamentoId, AvaliacaoRequest request) {
        Agendamento agendamento = agendamentoRepository.findDetalhadoById(agendamentoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Agendamento não encontrado: " + agendamentoId));

        if (!agendamento.getCliente().getId().equals(usuarioAutenticado.atual().getId())) {
            throw new AcessoNegadoException("Somente o cliente do atendimento pode avaliar.");
        }
        // A coluna agendamento_id é única, o que também barra envios simultâneos.
        if (avaliacaoRepository.existsByAgendamentoId(agendamentoId)) {
            throw new ConflitoNegocioException("Este atendimento já foi avaliado.");
        }

        Avaliacao avaliacao = new Avaliacao(agendamento, request.nota(), request.comentario());
        return AvaliacaoResponse.from(avaliacaoRepository.save(avaliacao));
    }

    @Transactional(readOnly = true)
    public AvaliacoesResumoResponse doEstabelecimento(Long estabelecimentoId, Pageable pageable) {
        autorizacaoEstabelecimentoService.buscar(estabelecimentoId);
        return new AvaliacoesResumoResponse(
                avaliacaoRepository.mediaDoEstabelecimento(estabelecimentoId),
                avaliacaoRepository
                        .findByAgendamentoOfertaVinculoEstabelecimentoId(estabelecimentoId, pageable)
                        .map(AvaliacaoResponse::from));
    }
}
