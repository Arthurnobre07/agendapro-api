package br.com.agendapro.service;

import br.com.agendapro.dto.CategoriaServicoRequest;
import br.com.agendapro.dto.CategoriaServicoResponse;
import br.com.agendapro.entity.CategoriaServico;
import br.com.agendapro.entity.Estabelecimento;
import br.com.agendapro.exception.RecursoNaoEncontradoException;
import br.com.agendapro.repository.CategoriaServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaServicoService {

    private final CategoriaServicoRepository categoriaRepository;
    private final AutorizacaoEstabelecimentoService autorizacaoEstabelecimentoService;

    public CategoriaServicoService(
            CategoriaServicoRepository categoriaRepository,
            AutorizacaoEstabelecimentoService autorizacaoEstabelecimentoService) {
        this.categoriaRepository = categoriaRepository;
        this.autorizacaoEstabelecimentoService = autorizacaoEstabelecimentoService;
    }

    @Transactional
    public CategoriaServicoResponse criar(Long estabelecimentoId, CategoriaServicoRequest request) {
        Estabelecimento estabelecimento = autorizacaoEstabelecimentoService.exigirProprietario(estabelecimentoId);
        CategoriaServico categoria = new CategoriaServico(
                estabelecimento,
                request.nome(),
                request.descricao()
        );
        return CategoriaServicoResponse.from(categoriaRepository.save(categoria));
    }

    @Transactional(readOnly = true)
    public List<CategoriaServicoResponse> listar(Long estabelecimentoId) {
        autorizacaoEstabelecimentoService.buscar(estabelecimentoId);
        return categoriaRepository.findByEstabelecimentoIdAndAtivoTrueOrderByNomeAsc(estabelecimentoId)
                .stream()
                .map(CategoriaServicoResponse::from)
                .toList();
    }

    @Transactional
    public CategoriaServicoResponse atualizar(Long categoriaId, CategoriaServicoRequest request) {
        CategoriaServico categoria = buscar(categoriaId);
        autorizacaoEstabelecimentoService.exigirProprietario(categoria.getEstabelecimento().getId());
        categoria.atualizar(request.nome(), request.descricao());
        return CategoriaServicoResponse.from(categoriaRepository.save(categoria));
    }

    @Transactional
    public void desativar(Long categoriaId) {
        CategoriaServico categoria = buscar(categoriaId);
        autorizacaoEstabelecimentoService.exigirProprietario(categoria.getEstabelecimento().getId());
        categoria.desativar();
        categoriaRepository.save(categoria);
    }

    @Transactional(readOnly = true)
    public CategoriaServico buscar(Long categoriaId) {
        CategoriaServico categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada: " + categoriaId));
        categoria.getEstabelecimento().getId();
        return categoria;
    }
}
