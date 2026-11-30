package br.com.agendapro.service;

import br.com.agendapro.dto.OfertaPublicaResponse;
import br.com.agendapro.repository.ProfissionalServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OfertaService {

    private final ProfissionalServicoRepository repository;

    public OfertaService(ProfissionalServicoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<OfertaPublicaResponse> doServico(Long servicoId) {
        return repository.findOfertasDoServico(servicoId).stream()
                .map(OfertaPublicaResponse::from)
                .toList();
    }
}
