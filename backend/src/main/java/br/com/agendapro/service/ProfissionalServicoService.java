package br.com.agendapro.service;

import br.com.agendapro.dto.ProfissionalServicoRequest;
import br.com.agendapro.dto.ProfissionalServicoResponse;
import br.com.agendapro.dto.ProfissionalServicoUpdateRequest;
import br.com.agendapro.entity.ProfissionalEstabelecimento;
import br.com.agendapro.entity.ProfissionalServico;
import br.com.agendapro.entity.Servico;
import br.com.agendapro.exception.ConflitoNegocioException;
import br.com.agendapro.exception.RecursoNaoEncontradoException;
import br.com.agendapro.repository.ProfissionalServicoRepository;
import br.com.agendapro.repository.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfissionalServicoService {

    private final ProfissionalServicoRepository profissionalServicoRepository;
    private final ServicoRepository servicoRepository;
    private final VinculoService vinculoService;

    public ProfissionalServicoService(
            ProfissionalServicoRepository profissionalServicoRepository,
            ServicoRepository servicoRepository,
            VinculoService vinculoService) {
        this.profissionalServicoRepository = profissionalServicoRepository;
        this.servicoRepository = servicoRepository;
        this.vinculoService = vinculoService;
    }

    @Transactional
    public ProfissionalServicoResponse associar(Long vinculoId, ProfissionalServicoRequest request) {
        ProfissionalEstabelecimento vinculo = vinculoService.exigirVinculoAtivo(vinculoId);
        vinculoService.exigirAcessoAoVinculo(vinculo);

        Servico servico = servicoRepository.findDetalhadoById(request.servicoId())
                .filter(Servico::getAtivo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Serviço não encontrado: " + request.servicoId()));

        if (!servico.getEstabelecimento().getId().equals(vinculo.getEstabelecimento().getId())) {
            throw new IllegalArgumentException(
                    "O serviço precisa pertencer ao mesmo estabelecimento do vínculo.");
        }

        if (profissionalServicoRepository.existsByVinculoIdAndServicoId(vinculoId, servico.getId())) {
            throw new ConflitoNegocioException("Este serviço já está associado ao profissional neste vínculo.");
        }

        ProfissionalServico oferta = new ProfissionalServico(
                vinculo,
                servico,
                request.precoPersonalizado(),
                request.duracaoPersonalizadaMinutos()
        );
        ProfissionalServico salvo = profissionalServicoRepository.save(oferta);
        return ProfissionalServicoResponse.from(buscarDetalhado(salvo.getId()));
    }

    @Transactional(readOnly = true)
    public List<ProfissionalServicoResponse> listarPorVinculo(Long vinculoId) {
        ProfissionalEstabelecimento vinculo = vinculoService.buscarDetalhado(vinculoId);
        vinculoService.exigirAcessoAoVinculo(vinculo);
        return profissionalServicoRepository.findByVinculoIdAndAtivoTrue(vinculoId).stream()
                .map(ps -> ProfissionalServicoResponse.from(buscarDetalhado(ps.getId())))
                .toList();
    }

    @Transactional
    public ProfissionalServicoResponse atualizar(Long id, ProfissionalServicoUpdateRequest request) {
        ProfissionalServico oferta = buscarDetalhado(id);
        vinculoService.exigirAcessoAoVinculo(oferta.getVinculo());
        oferta.atualizar(
                request.precoPersonalizado(),
                request.duracaoPersonalizadaMinutos(),
                request.ativo()
        );
        return ProfissionalServicoResponse.from(profissionalServicoRepository.save(oferta));
    }

    @Transactional(readOnly = true)
    public ProfissionalServico buscarDetalhado(Long id) {
        return profissionalServicoRepository.findDetalhadoById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Associação profissional-serviço não encontrada: " + id));
    }
}
