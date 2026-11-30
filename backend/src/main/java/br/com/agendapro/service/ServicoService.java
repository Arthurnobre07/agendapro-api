package br.com.agendapro.service;

import br.com.agendapro.dto.ServicoRequest;
import br.com.agendapro.dto.ServicoResponse;
import br.com.agendapro.entity.CategoriaServico;
import br.com.agendapro.entity.Estabelecimento;
import br.com.agendapro.entity.Servico;
import br.com.agendapro.exception.RecursoNaoEncontradoException;
import br.com.agendapro.repository.CategoriaServicoRepository;
import br.com.agendapro.repository.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicoService {

    private final ServicoRepository servicoRepository;
    private final CategoriaServicoRepository categoriaRepository;
    private final AutorizacaoEstabelecimentoService autorizacaoEstabelecimentoService;

    public ServicoService(
            ServicoRepository servicoRepository,
            CategoriaServicoRepository categoriaRepository,
            AutorizacaoEstabelecimentoService autorizacaoEstabelecimentoService) {
        this.servicoRepository = servicoRepository;
        this.categoriaRepository = categoriaRepository;
        this.autorizacaoEstabelecimentoService = autorizacaoEstabelecimentoService;
    }

    @Transactional
    public ServicoResponse criar(Long estabelecimentoId, ServicoRequest request) {
        Estabelecimento estabelecimento = autorizacaoEstabelecimentoService.exigirProprietario(estabelecimentoId);
        CategoriaServico categoria = exigirCategoriaDoEstabelecimento(request.categoriaId(), estabelecimentoId);

        Servico servico = new Servico(
                estabelecimento,
                categoria,
                request.nome(),
                request.descricao(),
                request.preco(),
                request.duracaoMinutos()
        );
        Servico salvo = servicoRepository.save(servico);
        return ServicoResponse.from(buscarEntidade(salvo.getId()));
    }

    @Transactional(readOnly = true)
    public List<ServicoResponse> listar(Long estabelecimentoId, Long categoriaId) {
        autorizacaoEstabelecimentoService.buscar(estabelecimentoId);
        List<Servico> servicos = categoriaId != null
                ? servicoRepository.findByEstabelecimentoIdAndCategoriaIdAndAtivoTrueOrderByNomeAsc(
                estabelecimentoId, categoriaId)
                : servicoRepository.findByEstabelecimentoIdAndAtivoTrueOrderByNomeAsc(estabelecimentoId);

        return servicos.stream()
                .map(s -> ServicoResponse.from(buscarEntidade(s.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ServicoResponse buscar(Long servicoId) {
        return ServicoResponse.from(buscarEntidade(servicoId));
    }

    @Transactional
    public ServicoResponse atualizar(Long servicoId, ServicoRequest request) {
        Servico servico = buscarEntidade(servicoId);
        autorizacaoEstabelecimentoService.exigirProprietario(servico.getEstabelecimento().getId());
        CategoriaServico categoria = exigirCategoriaDoEstabelecimento(
                request.categoriaId(),
                servico.getEstabelecimento().getId()
        );
        servico.atualizar(
                categoria,
                request.nome(),
                request.descricao(),
                request.preco(),
                request.duracaoMinutos()
        );
        return ServicoResponse.from(servicoRepository.save(servico));
    }

    @Transactional
    public void desativar(Long servicoId) {
        Servico servico = buscarEntidade(servicoId);
        autorizacaoEstabelecimentoService.exigirProprietario(servico.getEstabelecimento().getId());
        servico.desativar();
        servicoRepository.save(servico);
    }

    private Servico buscarEntidade(Long servicoId) {
        return servicoRepository.findDetalhadoById(servicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Serviço não encontrado: " + servicoId));
    }

    private CategoriaServico exigirCategoriaDoEstabelecimento(Long categoriaId, Long estabelecimentoId) {
        return categoriaRepository.findByIdAndEstabelecimentoId(categoriaId, estabelecimentoId)
                .filter(CategoriaServico::getAtivo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada neste estabelecimento: " + categoriaId));
    }
}
