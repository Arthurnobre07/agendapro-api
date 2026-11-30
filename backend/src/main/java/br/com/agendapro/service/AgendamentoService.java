package br.com.agendapro.service;

import br.com.agendapro.dto.AgendamentoRequest;
import br.com.agendapro.dto.AgendamentoResponse;
import br.com.agendapro.dto.ClienteResumoResponse;
import br.com.agendapro.dto.HorarioLivreResponse;
import br.com.agendapro.entity.Agendamento;
import br.com.agendapro.entity.ProfissionalServico;
import br.com.agendapro.entity.StatusAgendamento;
import br.com.agendapro.entity.StatusVinculo;
import br.com.agendapro.entity.Usuario;
import br.com.agendapro.exception.AcessoNegadoException;
import br.com.agendapro.exception.ConflitoNegocioException;
import br.com.agendapro.exception.RecursoNaoEncontradoException;
import br.com.agendapro.repository.AgendamentoRepository;
import br.com.agendapro.repository.AvaliacaoRepository;
import br.com.agendapro.repository.ProfissionalRepository;
import br.com.agendapro.repository.UsuarioRepository;
import br.com.agendapro.security.UsuarioAutenticado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AgendamentoService {

    private static final LocalDate DATA_MINIMA = LocalDate.of(1900, 1, 1);
    private static final LocalDate DATA_MAXIMA = LocalDate.of(2999, 12, 31);

    private final AgendamentoRepository agendamentoRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final ProfissionalRepository profissionalRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProfissionalServicoService profissionalServicoService;
    private final DisponibilidadeService disponibilidadeService;
    private final ProfissionalService profissionalService;
    private final AutorizacaoEstabelecimentoService autorizacaoEstabelecimentoService;
    private final UsuarioAutenticado usuarioAutenticado;

    public AgendamentoService(
            AgendamentoRepository agendamentoRepository,
            AvaliacaoRepository avaliacaoRepository,
            ProfissionalRepository profissionalRepository,
            UsuarioRepository usuarioRepository,
            ProfissionalServicoService profissionalServicoService,
            DisponibilidadeService disponibilidadeService,
            ProfissionalService profissionalService,
            AutorizacaoEstabelecimentoService autorizacaoEstabelecimentoService,
            UsuarioAutenticado usuarioAutenticado) {
        this.agendamentoRepository = agendamentoRepository;
        this.avaliacaoRepository = avaliacaoRepository;
        this.profissionalRepository = profissionalRepository;
        this.usuarioRepository = usuarioRepository;
        this.profissionalServicoService = profissionalServicoService;
        this.disponibilidadeService = disponibilidadeService;
        this.profissionalService = profissionalService;
        this.autorizacaoEstabelecimentoService = autorizacaoEstabelecimentoService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @Transactional
    public AgendamentoResponse criar(AgendamentoRequest request) {
        Usuario cliente = usuarioAutenticado.atual();
        ProfissionalServico oferta = profissionalServicoService.buscarDetalhado(request.profissionalServicoId());

        validarHorario(oferta, cliente.getId(), request.inicio(), oferta.getDuracaoEfetivaMinutos(), null);

        Agendamento salvo = agendamentoRepository.save(
                new Agendamento(cliente, oferta, request.inicio(), request.observacao()));
        return AgendamentoResponse.from(salvo, false);
    }

    @Transactional
    public AgendamentoResponse reagendar(Long id, LocalDateTime novoInicio) {
        Agendamento agendamento = buscar(id);
        exigirParticipante(agendamento);
        exigirPrazoDoCliente(agendamento);
        agendamento.exigirEmAberto("reagendados");
        if (agendamento.getInicio().equals(novoInicio)) {
            throw new IllegalArgumentException("Escolha um horário diferente do atual.");
        }

        validarHorario(agendamento.getOferta(), agendamento.getCliente().getId(), novoInicio,
                agendamento.getDuracaoMinutos(), agendamento.getId());

        agendamento.reagendar(novoInicio, RegrasAgenda.agora());
        return responder(agendamento);
    }

    @Transactional
    public AgendamentoResponse confirmar(Long id) {
        Agendamento agendamento = buscar(id);
        exigirEquipe(agendamento);
        agendamento.confirmar(RegrasAgenda.agora());
        return responder(agendamento);
    }

    @Transactional
    public AgendamentoResponse cancelar(Long id, String motivo) {
        Agendamento agendamento = buscar(id);
        exigirParticipante(agendamento);
        exigirPrazoDoCliente(agendamento);
        agendamento.cancelar(motivo, RegrasAgenda.agora());
        return responder(agendamento);
    }

    @Transactional
    public AgendamentoResponse concluir(Long id) {
        Agendamento agendamento = buscar(id);
        exigirEquipe(agendamento);
        agendamento.concluir(RegrasAgenda.agora());
        return responder(agendamento);
    }

    @Transactional(readOnly = true)
    public AgendamentoResponse detalhar(Long id) {
        Agendamento agendamento = buscar(id);
        exigirParticipante(agendamento);
        return responder(agendamento);
    }

    @Transactional(readOnly = true)
    public HorarioLivreResponse horariosParaReagendar(Long id, LocalDate data) {
        Agendamento agendamento = buscar(id);
        exigirParticipante(agendamento);
        agendamento.exigirEmAberto("reagendados");
        List<LocalDateTime> horarios = disponibilidadeService.calcularHorarios(
                agendamento.getOferta(), data, agendamento.getDuracaoMinutos(), agendamento.getId());
        return new HorarioLivreResponse(
                agendamento.getOferta().getId(), agendamento.getDuracaoMinutos(), horarios);
    }

    /** Histórico do cliente autenticado. */
    @Transactional(readOnly = true)
    public Page<AgendamentoResponse> meus(
            StatusAgendamento status, LocalDate inicio, LocalDate fim, Pageable pageable) {
        return responder(agendamentoRepository.findByClienteIdAndStatusInAndInicioBetween(
                usuarioAutenticado.atual().getId(), filtro(status), de(inicio), ate(fim), pageable));
    }

    @Transactional(readOnly = true)
    public Page<AgendamentoResponse> doProfissional(
            StatusAgendamento status, LocalDate inicio, LocalDate fim, Pageable pageable) {
        Long profissionalId = profissionalService.exigirProfissionalAtual().getId();
        return responder(agendamentoRepository.findByOfertaVinculoProfissionalIdAndStatusInAndInicioBetween(
                profissionalId, filtro(status), de(inicio), ate(fim), pageable));
    }

    @Transactional(readOnly = true)
    public Page<AgendamentoResponse> doEstabelecimento(
            Long estabelecimentoId, StatusAgendamento status, LocalDate inicio, LocalDate fim, Pageable pageable) {
        autorizacaoEstabelecimentoService.exigirProprietario(estabelecimentoId);
        return responder(agendamentoRepository.findByOfertaVinculoEstabelecimentoIdAndStatusInAndInicioBetween(
                estabelecimentoId, filtro(status), de(inicio), ate(fim), pageable));
    }

    @Transactional(readOnly = true)
    public List<ClienteResumoResponse> clientesDoEstabelecimento(Long estabelecimentoId) {
        autorizacaoEstabelecimentoService.exigirProprietario(estabelecimentoId);
        return agendamentoRepository.resumirClientes(estabelecimentoId);
    }

    /**
     * Regras de conflito. As travas fazem reservas simultâneas do mesmo profissional ou cliente
     * esperarem umas pelas outras. A ordem (profissional, depois cliente) é sempre a mesma.
     */
    private void validarHorario(
            ProfissionalServico oferta, Long clienteId, LocalDateTime inicio, int duracao, Long ignorarId) {
        if (!inicio.isAfter(RegrasAgenda.agora())) {
            throw new IllegalArgumentException("Escolha um horário no futuro.");
        }

        profissionalRepository.travarPorId(oferta.getVinculo().getProfissional().getId());
        usuarioRepository.travarPorId(clienteId);

        boolean clienteOcupado = agendamentoRepository.findSobrepostosDoCliente(
                        clienteId, StatusAgendamento.OCUPAM_HORARIO, inicio, inicio.plusMinutes(duracao))
                .stream()
                .anyMatch(a -> !a.getId().equals(ignorarId));
        if (clienteOcupado) {
            throw new ConflitoNegocioException("O cliente já tem um agendamento neste horário.");
        }

        if (!disponibilidadeService.calcularHorarios(oferta, inicio.toLocalDate(), duracao, ignorarId)
                .contains(inicio)) {
            throw new ConflitoNegocioException("Horário indisponível. Escolha um dos horários livres.");
        }
    }

    private Agendamento buscar(Long id) {
        return agendamentoRepository.findDetalhadoById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado: " + id));
    }

    private boolean ehEquipe(Agendamento a, Usuario usuario) {
        var vinculo = a.getOferta().getVinculo();
        boolean ehProprietario = vinculo.getEstabelecimento().getProprietarioEmail()
                .equalsIgnoreCase(usuario.getEmail());
        // Profissional só acessa a agenda enquanto o vínculo estiver ativo.
        boolean ehProfissional = vinculo.getStatus() == StatusVinculo.ATIVO
                && vinculo.getProfissional().getUsuario().getId().equals(usuario.getId());
        return ehProprietario || ehProfissional;
    }

    private void exigirEquipe(Agendamento a) {
        if (!ehEquipe(a, usuarioAutenticado.atual())) {
            throw new AcessoNegadoException("Somente o profissional ou o proprietário pode fazer isso.");
        }
    }

    private void exigirParticipante(Agendamento a) {
        Usuario usuario = usuarioAutenticado.atual();
        if (!a.getCliente().getId().equals(usuario.getId()) && !ehEquipe(a, usuario)) {
            throw new AcessoNegadoException("Sem permissão para este agendamento.");
        }
    }

    /** Depois do horário marcado, só a equipe pode cancelar ou reagendar (ex.: cliente faltou). */
    private void exigirPrazoDoCliente(Agendamento a) {
        if (!ehEquipe(a, usuarioAutenticado.atual()) && !a.getInicio().isAfter(RegrasAgenda.agora())) {
            throw new IllegalArgumentException("O horário já passou. Fale com o estabelecimento.");
        }
    }

    private AgendamentoResponse responder(Agendamento a) {
        return AgendamentoResponse.from(a, avaliacaoRepository.existsByAgendamentoId(a.getId()));
    }

    private Page<AgendamentoResponse> responder(Page<Agendamento> pagina) {
        List<Long> ids = pagina.getContent().stream().map(Agendamento::getId).toList();
        Set<Long> avaliados = ids.isEmpty()
                ? Set.of()
                : new HashSet<>(avaliacaoRepository.idsAvaliados(ids));
        return pagina.map(a -> AgendamentoResponse.from(a, avaliados.contains(a.getId())));
    }

    private Collection<StatusAgendamento> filtro(StatusAgendamento status) {
        return status == null ? EnumSet.allOf(StatusAgendamento.class) : EnumSet.of(status);
    }

    private LocalDateTime de(LocalDate inicio) {
        return (inicio == null ? DATA_MINIMA : inicio).atStartOfDay();
    }

    private LocalDateTime ate(LocalDate fim) {
        return (fim == null ? DATA_MAXIMA : fim).atTime(23, 59, 59);
    }
}
