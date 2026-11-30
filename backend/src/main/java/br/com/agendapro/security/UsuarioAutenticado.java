package br.com.agendapro.security;

import br.com.agendapro.entity.Usuario;
import br.com.agendapro.exception.AcessoNegadoException;
import br.com.agendapro.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UsuarioAutenticado {

    private final UsuarioRepository usuarioRepository;

    public UsuarioAutenticado(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public String emailAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal() == null
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AcessoNegadoException("Usuário não autenticado.");
        }
        return authentication.getName();
    }

    public Usuario atual() {
        return usuarioRepository.findByEmail(emailAtual())
                .orElseThrow(() -> new AcessoNegadoException("Usuário autenticado não encontrado."));
    }
}
