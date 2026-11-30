package br.com.agendapro.service;

import br.com.agendapro.dto.PerfilUpdateRequest;
import br.com.agendapro.dto.UsuarioResponse;
import br.com.agendapro.entity.Usuario;
import br.com.agendapro.security.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gestão dos dados do próprio cliente. */
@Service
public class PerfilService {

    private final UsuarioAutenticado usuarioAutenticado;

    public PerfilService(UsuarioAutenticado usuarioAutenticado) {
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @Transactional(readOnly = true)
    public UsuarioResponse meuPerfil() {
        return UsuarioResponse.de(usuarioAutenticado.atual());
    }

    @Transactional
    public UsuarioResponse atualizar(PerfilUpdateRequest request) {
        Usuario usuario = usuarioAutenticado.atual();
        String nome = request.nome() == null ? usuario.getNome() : request.nome().trim();
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        // Telefone vazio apaga o número; ausente mantém o atual.
        String telefone = request.telefone() == null
                ? usuario.getTelefone()
                : (request.telefone().isBlank() ? null : request.telefone().trim());
        usuario.atualizarPerfil(nome, telefone);
        return UsuarioResponse.de(usuario);
    }
}
