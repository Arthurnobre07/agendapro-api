package br.com.agendapro.service;

import br.com.agendapro.dto.BloqueioHorarioRequest;
import br.com.agendapro.dto.BloqueioHorarioResponse;
import br.com.agendapro.entity.BloqueioHorario;
import br.com.agendapro.entity.ProfissionalEstabelecimento;
import br.com.agendapro.exception.RecursoNaoEncontradoException;
import br.com.agendapro.repository.BloqueioHorarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BloqueioHorarioService {

    private final BloqueioHorarioRepository bloqueioHorarioRepository;
    private final VinculoService vinculoService;

    public BloqueioHorarioService(
            BloqueioHorarioRepository bloqueioHorarioRepository,
            VinculoService vinculoService) {
        this.bloqueioHorarioRepository = bloqueioHorarioRepository;
        this.vinculoService = vinculoService;
    }

    @Transactional
    public BloqueioHorarioResponse criar(Long vinculoId, BloqueioHorarioRequest request) {
        ProfissionalEstabelecimento vinculo = vinculoService.exigirVinculoAtivo(vinculoId);
        vinculoService.exigirAcessoAoVinculo(vinculo);
        validarIntervalo(request);

        BloqueioHorario bloqueio = new BloqueioHorario(
                vinculo,
                request.inicio(),
                request.fim(),
                request.motivo()
        );
        return BloqueioHorarioResponse.from(bloqueioHorarioRepository.save(bloqueio));
    }

    @Transactional(readOnly = true)
    public List<BloqueioHorarioResponse> listar(Long vinculoId) {
        ProfissionalEstabelecimento vinculo = vinculoService.buscarDetalhado(vinculoId);
        vinculoService.exigirAcessoAoVinculo(vinculo);
        return bloqueioHorarioRepository.findByVinculoIdOrderByInicioAsc(vinculoId).stream()
                .map(BloqueioHorarioResponse::from)
                .toList();
    }

    @Transactional
    public BloqueioHorarioResponse atualizar(Long id, BloqueioHorarioRequest request) {
        BloqueioHorario bloqueio = buscar(id);
        vinculoService.exigirAcessoAoVinculo(bloqueio.getVinculo());
        validarIntervalo(request);
        bloqueio.atualizar(request.inicio(), request.fim(), request.motivo());
        return BloqueioHorarioResponse.from(bloqueioHorarioRepository.save(bloqueio));
    }

    @Transactional
    public void remover(Long id) {
        BloqueioHorario bloqueio = buscar(id);
        vinculoService.exigirAcessoAoVinculo(bloqueio.getVinculo());
        bloqueioHorarioRepository.delete(bloqueio);
    }

    private BloqueioHorario buscar(Long id) {
        return bloqueioHorarioRepository.findDetalhadoById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Bloqueio não encontrado: " + id));
    }

    private void validarIntervalo(BloqueioHorarioRequest request) {
        if (!request.inicio().isBefore(request.fim())) {
            throw new IllegalArgumentException("inicio deve ser anterior a fim.");
        }
    }
}
