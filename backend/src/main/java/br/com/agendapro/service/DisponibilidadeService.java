package br.com.agendapro.service;

import br.com.agendapro.dto.DisponibilidadeRequest;
import br.com.agendapro.dto.DisponibilidadeResponse;
import br.com.agendapro.dto.HorarioLivreResponse;
import br.com.agendapro.entity.DiaSemana;
import br.com.agendapro.entity.Disponibilidade;
import br.com.agendapro.entity.ProfissionalEstabelecimento;
import br.com.agendapro.entity.ProfissionalServico;
import br.com.agendapro.entity.StatusAgendamento;
import br.com.agendapro.entity.StatusVinculo;
import br.com.agendapro.exception.RecursoNaoEncontradoException;
import br.com.agendapro.repository.AgendamentoRepository;
import br.com.agendapro.repository.BloqueioHorarioRepository;
import br.com.agendapro.repository.DisponibilidadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DisponibilidadeService {

    private final DisponibilidadeRepository disponibilidadeRepository;
    private final BloqueioHorarioRepository bloqueioHorarioRepository;
    private final VinculoService vinculoService;
    private final ProfissionalServicoService profissionalServicoService;
    private final AgendamentoRepository agendamentoRepository;

    public DisponibilidadeService(
            DisponibilidadeRepository disponibilidadeRepository,
            BloqueioHorarioRepository bloqueioHorarioRepository,
            VinculoService vinculoService,
            ProfissionalServicoService profissionalServicoService,
            AgendamentoRepository agendamentoRepository) {
        this.disponibilidadeRepository = disponibilidadeRepository;
        this.bloqueioHorarioRepository = bloqueioHorarioRepository;
        this.vinculoService = vinculoService;
        this.profissionalServicoService = profissionalServicoService;
        this.agendamentoRepository = agendamentoRepository;
    }

    @Transactional
    public DisponibilidadeResponse criar(Long vinculoId, DisponibilidadeRequest request) {
        ProfissionalEstabelecimento vinculo = vinculoService.exigirVinculoAtivo(vinculoId);
        vinculoService.exigirAcessoAoVinculo(vinculo);
        validarIntervalo(request.horaInicio(), request.horaFim());

        Disponibilidade disponibilidade = new Disponibilidade(
                vinculo,
                request.diaSemana(),
                request.horaInicio(),
                request.horaFim()
        );
        return DisponibilidadeResponse.from(disponibilidadeRepository.save(disponibilidade));
    }

    @Transactional(readOnly = true)
    public List<DisponibilidadeResponse> listar(Long vinculoId) {
        ProfissionalEstabelecimento vinculo = vinculoService.buscarDetalhado(vinculoId);
        vinculoService.exigirAcessoAoVinculo(vinculo);
        return disponibilidadeRepository
                .findByVinculoIdAndAtivoTrueOrderByDiaSemanaAscHoraInicioAsc(vinculoId)
                .stream()
                .map(DisponibilidadeResponse::from)
                .toList();
    }

    @Transactional
    public DisponibilidadeResponse atualizar(Long id, DisponibilidadeRequest request) {
        Disponibilidade disponibilidade = buscar(id);
        vinculoService.exigirAcessoAoVinculo(disponibilidade.getVinculo());
        validarIntervalo(request.horaInicio(), request.horaFim());
        disponibilidade.atualizar(
                request.diaSemana(),
                request.horaInicio(),
                request.horaFim(),
                request.ativo()
        );
        return DisponibilidadeResponse.from(disponibilidadeRepository.save(disponibilidade));
    }

    @Transactional
    public void remover(Long id) {
        Disponibilidade disponibilidade = buscar(id);
        vinculoService.exigirAcessoAoVinculo(disponibilidade.getVinculo());
        disponibilidade.desativar();
        disponibilidadeRepository.save(disponibilidade);
    }

    @Transactional(readOnly = true)
    public HorarioLivreResponse horariosLivres(Long profissionalServicoId, LocalDate data) {
        ProfissionalServico oferta = profissionalServicoService.buscarDetalhado(profissionalServicoId);
        int duracao = oferta.getDuracaoEfetivaMinutos();
        return new HorarioLivreResponse(
                profissionalServicoId, duracao, calcularHorarios(oferta, data, duracao, null));
    }

    /**
     * Horários em que o profissional pode atender: disponibilidade, menos bloqueios e agendamentos.
     *
     * @param ignorarAgendamentoId agendamento que está sendo reagendado (não conflita consigo mesmo)
     */
    @Transactional(readOnly = true)
    public List<LocalDateTime> calcularHorarios(
            ProfissionalServico oferta, LocalDate data, int duracao, Long ignorarAgendamentoId) {
        if (data == null) {
            throw new IllegalArgumentException("Informe a data no formato YYYY-MM-DD.");
        }
        exigirOfertaAgendavel(oferta);

        ProfissionalEstabelecimento vinculo = oferta.getVinculo();
        DiaSemana diaSemana = mapearDia(data.getDayOfWeek());

        List<RegrasAgenda.Faixa> faixas = disponibilidadeRepository
                .findByVinculoIdAndDiaSemanaAndAtivoTrue(vinculo.getId(), diaSemana)
                .stream()
                .map(d -> new RegrasAgenda.Faixa(d.getHoraInicio(), d.getHoraFim()))
                .toList();

        LocalDateTime inicioDia = data.atStartOfDay();
        LocalDateTime fimDia = data.plusDays(1).atStartOfDay();

        List<RegrasAgenda.Intervalo> ocupados = new ArrayList<>();
        bloqueioHorarioRepository.findSobrepostos(vinculo.getId(), inicioDia, fimDia)
                .forEach(b -> ocupados.add(new RegrasAgenda.Intervalo(b.getInicio(), b.getFim())));
        // Vale a agenda do profissional em todos os estabelecimentos.
        agendamentoRepository.findSobrepostosDoProfissional(
                        vinculo.getProfissional().getId(), StatusAgendamento.OCUPAM_HORARIO, inicioDia, fimDia)
                .stream()
                .filter(a -> !a.getId().equals(ignorarAgendamentoId))
                .forEach(a -> ocupados.add(new RegrasAgenda.Intervalo(a.getInicio(), a.getFim())));

        return RegrasAgenda.horariosLivres(data, duracao, faixas, ocupados, RegrasAgenda.agora());
    }

    private void exigirOfertaAgendavel(ProfissionalServico oferta) {
        if (!Boolean.TRUE.equals(oferta.getAtivo()) || !Boolean.TRUE.equals(oferta.getServico().getAtivo())) {
            throw new IllegalArgumentException("A oferta de serviço está inativa.");
        }
        if (oferta.getVinculo().getStatus() != StatusVinculo.ATIVO) {
            throw new IllegalArgumentException("O profissional não atende mais neste estabelecimento.");
        }
        if (!Boolean.TRUE.equals(oferta.getVinculo().getEstabelecimento().getAtivo())) {
            throw new IllegalArgumentException("O estabelecimento está inativo.");
        }
    }

    private Disponibilidade buscar(Long id) {
        return disponibilidadeRepository.findDetalhadoById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disponibilidade não encontrada: " + id));
    }

    private void validarIntervalo(LocalTime inicio, LocalTime fim) {
        if (!inicio.isBefore(fim)) {
            throw new IllegalArgumentException("horaInicio deve ser anterior a horaFim.");
        }
    }

    private DiaSemana mapearDia(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> DiaSemana.SEGUNDA;
            case TUESDAY -> DiaSemana.TERCA;
            case WEDNESDAY -> DiaSemana.QUARTA;
            case THURSDAY -> DiaSemana.QUINTA;
            case FRIDAY -> DiaSemana.SEXTA;
            case SATURDAY -> DiaSemana.SABADO;
            case SUNDAY -> DiaSemana.DOMINGO;
        };
    }
}
