package br.com.agendapro.service;

import br.com.agendapro.dto.DisponibilidadeRequest;
import br.com.agendapro.dto.DisponibilidadeResponse;
import br.com.agendapro.dto.HorarioLivreResponse;
import br.com.agendapro.entity.BloqueioHorario;
import br.com.agendapro.entity.DiaSemana;
import br.com.agendapro.entity.Disponibilidade;
import br.com.agendapro.entity.ProfissionalEstabelecimento;
import br.com.agendapro.entity.ProfissionalServico;
import br.com.agendapro.exception.RecursoNaoEncontradoException;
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

    public DisponibilidadeService(
            DisponibilidadeRepository disponibilidadeRepository,
            BloqueioHorarioRepository bloqueioHorarioRepository,
            VinculoService vinculoService,
            ProfissionalServicoService profissionalServicoService) {
        this.disponibilidadeRepository = disponibilidadeRepository;
        this.bloqueioHorarioRepository = bloqueioHorarioRepository;
        this.vinculoService = vinculoService;
        this.profissionalServicoService = profissionalServicoService;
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
        if (data == null) {
            throw new IllegalArgumentException("Informe a data no formato YYYY-MM-DD.");
        }

        ProfissionalServico oferta = profissionalServicoService.buscarDetalhado(profissionalServicoId);
        if (!Boolean.TRUE.equals(oferta.getAtivo())) {
            throw new IllegalArgumentException("A oferta de serviço está inativa.");
        }

        ProfissionalEstabelecimento vinculo = oferta.getVinculo();
        DiaSemana diaSemana = mapearDia(data.getDayOfWeek());
        int duracao = oferta.getDuracaoEfetivaMinutos();

        List<Disponibilidade> faixas = disponibilidadeRepository
                .findByVinculoIdAndDiaSemanaAndAtivoTrue(vinculo.getId(), diaSemana);

        LocalDateTime inicioDia = data.atStartOfDay();
        LocalDateTime fimDia = data.plusDays(1).atStartOfDay();
        List<BloqueioHorario> bloqueios = bloqueioHorarioRepository.findSobrepostos(
                vinculo.getId(), inicioDia, fimDia);

        List<LocalDateTime> horarios = new ArrayList<>();
        for (Disponibilidade faixa : faixas) {
            LocalDateTime cursor = LocalDateTime.of(data, faixa.getHoraInicio());
            LocalDateTime limite = LocalDateTime.of(data, faixa.getHoraFim());

            while (!cursor.plusMinutes(duracao).isAfter(limite)) {
                LocalDateTime fimSlot = cursor.plusMinutes(duracao);
                if (!sobrepoeBloqueio(cursor, fimSlot, bloqueios)) {
                    horarios.add(cursor);
                }
                cursor = cursor.plusMinutes(duracao);
            }
        }

        return new HorarioLivreResponse(profissionalServicoId, duracao, horarios);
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

    private boolean sobrepoeBloqueio(
            LocalDateTime inicio,
            LocalDateTime fim,
            List<BloqueioHorario> bloqueios) {
        return bloqueios.stream().anyMatch(b -> inicio.isBefore(b.getFim()) && fim.isAfter(b.getInicio()));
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
