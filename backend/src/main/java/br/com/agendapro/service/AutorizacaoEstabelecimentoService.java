package br.com.agendapro.service;

import br.com.agendapro.entity.Estabelecimento;
import br.com.agendapro.entity.Usuario;
import br.com.agendapro.exception.AcessoNegadoException;
import br.com.agendapro.exception.RecursoNaoEncontradoException;
import br.com.agendapro.repository.EstabelecimentoRepository;
import br.com.agendapro.security.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutorizacaoEstabelecimentoService {

    private final EstabelecimentoRepository estabelecimentoRepository;
    private final UsuarioAutenticado usuarioAutenticado;

    public AutorizacaoEstabelecimentoService(
            EstabelecimentoRepository estabelecimentoRepository,
            UsuarioAutenticado usuarioAutenticado) {
        this.estabelecimentoRepository = estabelecimentoRepository;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @Transactional(readOnly = true)
    public Estabelecimento exigirProprietario(Long estabelecimentoId) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(estabelecimentoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Estabelecimento não encontrado: " + estabelecimentoId));

        Usuario usuario = usuarioAutenticado.atual();
        if (!estabelecimento.getProprietarioEmail().equalsIgnoreCase(usuario.getEmail())) {
            throw new AcessoNegadoException("Você não é o proprietário deste estabelecimento.");
        }
        return estabelecimento;
    }

    @Transactional(readOnly = true)
    public Estabelecimento buscar(Long estabelecimentoId) {
        return estabelecimentoRepository.findById(estabelecimentoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Estabelecimento não encontrado: " + estabelecimentoId));
    }
}
