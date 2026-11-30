package br.com.agendapro.service;

import br.com.agendapro.dto.ConviteRequest;
import br.com.agendapro.dto.VinculoResponse;
import br.com.agendapro.entity.Estabelecimento;
import br.com.agendapro.entity.OrigemVinculo;
import br.com.agendapro.entity.Profissional;
import br.com.agendapro.entity.ProfissionalEstabelecimento;
import br.com.agendapro.entity.StatusVinculo;
import br.com.agendapro.entity.Usuario;
import br.com.agendapro.exception.AcessoNegadoException;
import br.com.agendapro.exception.ConflitoNegocioException;
import br.com.agendapro.exception.RecursoNaoEncontradoException;
import br.com.agendapro.repository.ProfissionalEstabelecimentoRepository;
import br.com.agendapro.repository.ProfissionalRepository;
import br.com.agendapro.security.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;

@Service
public class VinculoService {

    private final ProfissionalEstabelecimentoRepository vinculoRepository;
    private final ProfissionalRepository profissionalRepository;
    private final AutorizacaoEstabelecimentoService autorizacaoEstabelecimentoService;
    private final ProfissionalService profissionalService;
    private final UsuarioAutenticado usuarioAutenticado;

    public VinculoService(
            ProfissionalEstabelecimentoRepository vinculoRepository,
            ProfissionalRepository profissionalRepository,
            AutorizacaoEstabelecimentoService autorizacaoEstabelecimentoService,
            ProfissionalService profissionalService,
            UsuarioAutenticado usuarioAutenticado) {
        this.vinculoRepository = vinculoRepository;
        this.profissionalRepository = profissionalRepository;
        this.autorizacaoEstabelecimentoService = autorizacaoEstabelecimentoService;
        this.profissionalService = profissionalService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @Transactional
    public VinculoResponse convidar(Long estabelecimentoId, ConviteRequest request) {
        Estabelecimento estabelecimento = autorizacaoEstabelecimentoService.exigirProprietario(estabelecimentoId);
        Usuario admin = usuarioAutenticado.atual();

        Profissional profissional = profissionalRepository
                .findByUsuarioEmailIgnoreCase(request.profissionalEmail().trim().toLowerCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Profissional não encontrado para o e-mail informado."));

        garantirSemVinculoAberto(profissional.getId(), estabelecimento.getId());

        ProfissionalEstabelecimento vinculo = new ProfissionalEstabelecimento(
                profissional,
                estabelecimento,
                OrigemVinculo.CONVITE,
                admin,
                request.expiraEm()
        );
        return VinculoResponse.from(vinculoRepository.save(vinculo));
    }

    @Transactional(readOnly = true)
    public List<VinculoResponse> listarMeusConvites() {
        Profissional profissional = profissionalService.exigirProfissionalAtual();
        return vinculoRepository.findConvitesPendentes(profissional.getId(), StatusVinculo.PENDENTE)
                .stream()
                .map(VinculoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VinculoResponse> listarMeusVinculosAtivos() {
        Profissional profissional = profissionalService.exigirProfissionalAtual();
        return vinculoRepository
                .findAtivosDetalhados(profissional.getId(), StatusVinculo.ATIVO)
                .stream()
                .map(VinculoResponse::from)
                .toList();
    }

    @Transactional
    public VinculoResponse aceitar(Long vinculoId) {
        ProfissionalEstabelecimento vinculo = exigirVinculoDoProfissionalAtual(vinculoId);
        validarPendente(vinculo, OrigemVinculo.CONVITE);
        vinculo.aceitar();
        return VinculoResponse.from(vinculoRepository.save(vinculo));
    }

    @Transactional
    public VinculoResponse recusar(Long vinculoId) {
        ProfissionalEstabelecimento vinculo = exigirVinculoDoProfissionalAtual(vinculoId);
        validarPendente(vinculo, OrigemVinculo.CONVITE);
        vinculo.recusar();
        return VinculoResponse.from(vinculoRepository.save(vinculo));
    }

    @Transactional
    public VinculoResponse solicitar(Long estabelecimentoId) {
        Estabelecimento estabelecimento = autorizacaoEstabelecimentoService.buscar(estabelecimentoId);
        Profissional profissional = profissionalService.exigirProfissionalAtual();
        Usuario usuario = usuarioAutenticado.atual();

        garantirSemVinculoAberto(profissional.getId(), estabelecimento.getId());

        ProfissionalEstabelecimento vinculo = new ProfissionalEstabelecimento(
                profissional,
                estabelecimento,
                OrigemVinculo.SOLICITACAO,
                usuario,
                null
        );
        return VinculoResponse.from(vinculoRepository.save(vinculo));
    }

    @Transactional(readOnly = true)
    public List<VinculoResponse> listarSolicitacoes(Long estabelecimentoId) {
        autorizacaoEstabelecimentoService.exigirProprietario(estabelecimentoId);
        return vinculoRepository.findByEstabelecimentoIdAndStatusAndOrigem(
                        estabelecimentoId,
                        StatusVinculo.PENDENTE,
                        OrigemVinculo.SOLICITACAO
                ).stream()
                .map(this::carregarDetalhe)
                .map(VinculoResponse::from)
                .toList();
    }

    @Transactional
    public VinculoResponse aprovar(Long vinculoId) {
        ProfissionalEstabelecimento vinculo = buscarDetalhado(vinculoId);
        autorizacaoEstabelecimentoService.exigirProprietario(vinculo.getEstabelecimento().getId());
        validarPendente(vinculo, OrigemVinculo.SOLICITACAO);
        vinculo.aceitar();
        return VinculoResponse.from(vinculoRepository.save(vinculo));
    }

    @Transactional
    public VinculoResponse recusarSolicitacao(Long vinculoId) {
        ProfissionalEstabelecimento vinculo = buscarDetalhado(vinculoId);
        autorizacaoEstabelecimentoService.exigirProprietario(vinculo.getEstabelecimento().getId());
        validarPendente(vinculo, OrigemVinculo.SOLICITACAO);
        vinculo.recusar();
        return VinculoResponse.from(vinculoRepository.save(vinculo));
    }

    @Transactional
    public VinculoResponse encerrar(Long vinculoId) {
        ProfissionalEstabelecimento vinculo = buscarDetalhado(vinculoId);
        Usuario usuario = usuarioAutenticado.atual();

        boolean ehProprietario = vinculo.getEstabelecimento().getProprietarioEmail()
                .equalsIgnoreCase(usuario.getEmail());
        boolean ehProfissional = vinculo.getProfissional().getUsuario().getEmail()
                .equalsIgnoreCase(usuario.getEmail());

        if (!ehProprietario && !ehProfissional) {
            throw new AcessoNegadoException("Sem permissão para encerrar este vínculo.");
        }
        if (vinculo.getStatus() != StatusVinculo.ATIVO) {
            throw new IllegalArgumentException("Somente vínculos ativos podem ser encerrados.");
        }

        vinculo.encerrar();
        return VinculoResponse.from(vinculoRepository.save(vinculo));
    }

    @Transactional(readOnly = true)
    public List<VinculoResponse> listarAtivosDoEstabelecimento(Long estabelecimentoId) {
        autorizacaoEstabelecimentoService.buscar(estabelecimentoId);
        return vinculoRepository.findByEstabelecimentoIdAndStatus(estabelecimentoId, StatusVinculo.ATIVO)
                .stream()
                .map(this::carregarDetalhe)
                .map(VinculoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProfissionalEstabelecimento buscarDetalhado(Long vinculoId) {
        return vinculoRepository.findDetalhadoById(vinculoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Vínculo não encontrado: " + vinculoId));
    }

    @Transactional(readOnly = true)
    public ProfissionalEstabelecimento exigirVinculoAtivo(Long vinculoId) {
        ProfissionalEstabelecimento vinculo = buscarDetalhado(vinculoId);
        if (vinculo.getStatus() != StatusVinculo.ATIVO) {
            throw new IllegalArgumentException("O vínculo precisa estar ativo.");
        }
        return vinculo;
    }

    @Transactional(readOnly = true)
    public void exigirAcessoAoVinculo(ProfissionalEstabelecimento vinculo) {
        Usuario usuario = usuarioAutenticado.atual();
        boolean ehProprietario = vinculo.getEstabelecimento().getProprietarioEmail()
                .equalsIgnoreCase(usuario.getEmail());
        boolean ehProfissional = vinculo.getProfissional().getUsuario().getEmail()
                .equalsIgnoreCase(usuario.getEmail());
        if (!ehProprietario && !ehProfissional) {
            throw new AcessoNegadoException("Sem permissão para este vínculo.");
        }
    }

    private ProfissionalEstabelecimento carregarDetalhe(ProfissionalEstabelecimento vinculo) {
        return buscarDetalhado(vinculo.getId());
    }

    private ProfissionalEstabelecimento exigirVinculoDoProfissionalAtual(Long vinculoId) {
        Profissional profissional = profissionalService.exigirProfissionalAtual();
        ProfissionalEstabelecimento vinculo = buscarDetalhado(vinculoId);
        if (!vinculo.getProfissional().getId().equals(profissional.getId())) {
            throw new AcessoNegadoException("Este convite não pertence ao profissional autenticado.");
        }
        return vinculo;
    }

    private void validarPendente(ProfissionalEstabelecimento vinculo, OrigemVinculo origemEsperada) {
        if (vinculo.getStatus() != StatusVinculo.PENDENTE) {
            throw new IllegalArgumentException("O vínculo não está pendente.");
        }
        if (vinculo.getOrigem() != origemEsperada) {
            throw new IllegalArgumentException("Origem do vínculo incompatível com esta operação.");
        }
        if (vinculo.getExpiraEm() != null && vinculo.getExpiraEm().isBefore(java.time.LocalDateTime.now())) {
            throw new IllegalArgumentException("O convite/solicitação expirou.");
        }
    }

    private void garantirSemVinculoAberto(Long profissionalId, Long estabelecimentoId) {
        boolean existe = vinculoRepository.existsByProfissionalIdAndEstabelecimentoIdAndStatusIn(
                profissionalId,
                estabelecimentoId,
                EnumSet.of(StatusVinculo.PENDENTE, StatusVinculo.ATIVO)
        );
        if (existe) {
            throw new ConflitoNegocioException(
                    "Já existe um vínculo pendente ou ativo entre este profissional e o estabelecimento.");
        }
    }
}
