package br.com.agendapro.service;

import br.com.agendapro.dto.ProfissionalRequest;
import br.com.agendapro.dto.ProfissionalResponse;
import br.com.agendapro.entity.PapelUsuario;
import br.com.agendapro.entity.Profissional;
import br.com.agendapro.entity.Usuario;
import br.com.agendapro.exception.ConflitoNegocioException;
import br.com.agendapro.exception.RecursoNaoEncontradoException;
import br.com.agendapro.repository.ProfissionalRepository;
import br.com.agendapro.security.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfissionalService {

    private final ProfissionalRepository profissionalRepository;
    private final UsuarioAutenticado usuarioAutenticado;

    public ProfissionalService(
            ProfissionalRepository profissionalRepository,
            UsuarioAutenticado usuarioAutenticado) {
        this.profissionalRepository = profissionalRepository;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @Transactional
    public ProfissionalResponse cadastrarMeuPerfil(ProfissionalRequest request) {
        Usuario usuario = usuarioAutenticado.atual();
        if (profissionalRepository.existsByUsuarioId(usuario.getId())) {
            throw new ConflitoNegocioException("Já existe um perfil profissional para este usuário.");
        }

        usuario.getPapeis().add(PapelUsuario.PROFISSIONAL);
        Profissional profissional = new Profissional(
                usuario,
                request.bio(),
                request.especialidade()
        );
        return ProfissionalResponse.from(profissionalRepository.save(profissional));
    }

    @Transactional(readOnly = true)
    public ProfissionalResponse meuPerfil() {
        return ProfissionalResponse.from(exigirProfissionalAtual());
    }

    @Transactional(readOnly = true)
    public ProfissionalResponse buscar(Long id) {
        Profissional profissional = profissionalRepository.findDetalhadoById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional não encontrado: " + id));
        return ProfissionalResponse.from(profissional);
    }

    @Transactional
    public ProfissionalResponse atualizarMeuPerfil(ProfissionalRequest request) {
        Profissional profissional = exigirProfissionalAtual();
        profissional.atualizar(request.bio(), request.especialidade());
        return ProfissionalResponse.from(profissionalRepository.save(profissional));
    }

    @Transactional(readOnly = true)
    public Profissional exigirProfissionalAtual() {
        Profissional profissional = profissionalRepository
                .findByUsuarioEmailIgnoreCase(usuarioAutenticado.emailAtual())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Perfil profissional não encontrado."));
        profissional.getUsuario().getEmail();
        return profissional;
    }
}
