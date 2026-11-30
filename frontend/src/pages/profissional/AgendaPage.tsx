import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { PageHeader } from '../../components/PageHeader';
import { StateBlock } from '../../components/StateBlock';
import {
  bloqueioApi,
  disponibilidadeApi,
  profissionalApi,
  profissionalServicoApi,
} from '../../services/api';
import type {
  BloqueioHorario,
  DiaSemana,
  Disponibilidade,
  HorarioLivreResponse,
  ProfissionalServico,
  Vinculo,
} from '../../types';
import { DIAS_SEMANA } from '../../types';

export function AgendaPage() {
  const [vinculos, setVinculos] = useState<Vinculo[]>([]);
  const [vinculoId, setVinculoId] = useState('');
  const [disponibilidades, setDisponibilidades] = useState<Disponibilidade[]>([]);
  const [bloqueios, setBloqueios] = useState<BloqueioHorario[]>([]);
  const [ofertas, setOfertas] = useState<ProfissionalServico[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');

  const [diaSemana, setDiaSemana] = useState<DiaSemana>('SEGUNDA');
  const [horaInicio, setHoraInicio] = useState('09:00');
  const [horaFim, setHoraFim] = useState('18:00');
  const [inicioBloqueio, setInicioBloqueio] = useState('');
  const [fimBloqueio, setFimBloqueio] = useState('');
  const [motivo, setMotivo] = useState('');

  const [ofertaId, setOfertaId] = useState('');
  const [dataConsulta, setDataConsulta] = useState(() => new Date().toISOString().slice(0, 10));
  const [livres, setLivres] = useState<HorarioLivreResponse | null>(null);

  const vinculoAtual = useMemo(
    () => vinculos.find((v) => String(v.id) === vinculoId) ?? null,
    [vinculos, vinculoId]
  );

  async function carregarVinculos() {
    setLoading(true);
    setError('');
    try {
      await profissionalApi.meuPerfil();
      const ativos = await profissionalApi.listarVinculosAtivos();
      setVinculos(ativos);
      if (!vinculoId && ativos[0]) setVinculoId(String(ativos[0].id));
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Não foi possível carregar a agenda.');
    } finally {
      setLoading(false);
    }
  }

  async function carregarAgenda(id: string) {
    if (!id) return;
    try {
      const [disp, bloq, offs] = await Promise.all([
        disponibilidadeApi.listar(Number(id)),
        bloqueioApi.listar(Number(id)),
        profissionalServicoApi.listarPorVinculo(Number(id)),
      ]);
      setDisponibilidades(disp);
      setBloqueios(bloq);
      setOfertas(offs);
      if (offs[0]) setOfertaId(String(offs[0].id));
      else setOfertaId('');
      setLivres(null);
    } catch (e) {
      setMsg(e instanceof Error ? e.message : 'Falha ao carregar dados da agenda.');
    }
  }

  useEffect(() => {
    void carregarVinculos();
  }, []);

  useEffect(() => {
    if (vinculoId) void carregarAgenda(vinculoId);
  }, [vinculoId]);

  async function salvarDisponibilidade(e: FormEvent) {
    e.preventDefault();
    setMsg('');
    try {
      await disponibilidadeApi.criar(Number(vinculoId), {
        diaSemana,
        horaInicio: `${horaInicio}:00`.slice(0, 8),
        horaFim: `${horaFim}:00`.slice(0, 8),
      });
      setMsg('Disponibilidade salva.');
      await carregarAgenda(vinculoId);
    } catch (err) {
      setMsg(err instanceof Error ? err.message : 'Falha ao salvar.');
    }
  }

  async function salvarBloqueio(e: FormEvent) {
    e.preventDefault();
    setMsg('');
    try {
      await bloqueioApi.criar(Number(vinculoId), {
        inicio: inicioBloqueio.length === 16 ? `${inicioBloqueio}:00` : inicioBloqueio,
        fim: fimBloqueio.length === 16 ? `${fimBloqueio}:00` : fimBloqueio,
        motivo: motivo || null,
      });
      setInicioBloqueio('');
      setFimBloqueio('');
      setMotivo('');
      setMsg('Bloqueio registrado.');
      await carregarAgenda(vinculoId);
    } catch (err) {
      setMsg(err instanceof Error ? err.message : 'Falha ao bloquear.');
    }
  }

  async function consultarLivres(e: FormEvent) {
    e.preventDefault();
    if (!ofertaId) return;
    setMsg('');
    try {
      const result = await profissionalServicoApi.horariosLivres(Number(ofertaId), dataConsulta);
      setLivres(result);
    } catch (err) {
      setMsg(err instanceof Error ? err.message : 'Falha ao consultar horários livres.');
    }
  }

  return (
    <main className="shell page-body">
      <PageHeader
        eyebrow="AGENDA"
        title="Minha agenda profissional"
        description="Monte sua disponibilidade semanal, registre bloqueios e visualize horários livres."
        actions={
          <Link className="btn btn-ghost" to="/profissional">
            Voltar aos vínculos
          </Link>
        }
      />

      {msg && <p className="flash">{msg}</p>}

      <StateBlock loading={loading} error={error} onRetry={() => void carregarVinculos()}>
        <section className="panel mb-lg">
          <label className="inline-field">
            Estabelecimento / vínculo
            <select value={vinculoId} onChange={(e) => setVinculoId(e.target.value)}>
              <option value="">Selecione</option>
              {vinculos.map((v) => (
                <option key={v.id} value={v.id}>
                  {v.estabelecimentoNome}
                </option>
              ))}
            </select>
          </label>
          {vinculos.length === 0 && (
            <p className="state">
              Você ainda não tem vínculos ativos.{' '}
              <Link to="/profissional">Aceite um convite ou solicite vínculo</Link>.
            </p>
          )}
          {vinculoAtual && (
            <p className="page-desc">
              Agenda de <strong>{vinculoAtual.estabelecimentoNome}</strong>
            </p>
          )}
        </section>

        {vinculoId && (
          <>
            <div className="grid-2">
              <section className="panel">
                <h2 className="panel-title">Grade semanal</h2>
                <div className="week-grid">
                  {DIAS_SEMANA.map((dia) => {
                    const faixas = disponibilidades.filter((d) => d.diaSemana === dia.value);
                    return (
                      <div className="week-day" key={dia.value}>
                        <strong>{dia.label}</strong>
                        {faixas.length === 0 ? (
                          <span className="muted">Sem faixa</span>
                        ) : (
                          faixas.map((f) => (
                            <div className="slot" key={f.id}>
                              <span>
                                {f.horaInicio.slice(0, 5)} – {f.horaFim.slice(0, 5)}
                              </span>
                              <button
                                type="button"
                                className="btn btn-xs btn-danger"
                                onClick={() =>
                                  void disponibilidadeApi
                                    .remover(f.id)
                                    .then(() => carregarAgenda(vinculoId))
                                    .catch((err: Error) => setMsg(err.message))
                                }
                              >
                                Remover
                              </button>
                            </div>
                          ))
                        )}
                      </div>
                    );
                  })}
                </div>

                <form className="form-stack mt-lg" onSubmit={salvarDisponibilidade}>
                  <h3 className="form-title">Adicionar faixa</h3>
                  <div className="form-row">
                    <label>
                      Dia
                      <select
                        value={diaSemana}
                        onChange={(e) => setDiaSemana(e.target.value as DiaSemana)}
                      >
                        {DIAS_SEMANA.map((d) => (
                          <option key={d.value} value={d.value}>
                            {d.label}
                          </option>
                        ))}
                      </select>
                    </label>
                    <label>
                      Início
                      <input
                        type="time"
                        required
                        value={horaInicio}
                        onChange={(e) => setHoraInicio(e.target.value)}
                      />
                    </label>
                    <label>
                      Fim
                      <input
                        type="time"
                        required
                        value={horaFim}
                        onChange={(e) => setHoraFim(e.target.value)}
                      />
                    </label>
                  </div>
                  <button className="btn btn-primary" type="submit">
                    Salvar disponibilidade
                  </button>
                </form>
              </section>

              <section className="panel">
                <h2 className="panel-title">Bloqueios</h2>
                {bloqueios.length === 0 ? (
                  <p className="state">Sem bloqueios.</p>
                ) : (
                  <div className="list-stack">
                    {bloqueios.map((b) => (
                      <article className="list-row" key={b.id}>
                        <div>
                          <h3>
                            {new Date(b.inicio).toLocaleString('pt-BR')} →{' '}
                            {new Date(b.fim).toLocaleString('pt-BR')}
                          </h3>
                          <p>{b.motivo || 'Sem motivo'}</p>
                        </div>
                        <button
                          type="button"
                          className="btn btn-sm btn-danger"
                          onClick={() =>
                            void bloqueioApi
                              .remover(b.id)
                              .then(() => carregarAgenda(vinculoId))
                              .catch((err: Error) => setMsg(err.message))
                          }
                        >
                          Remover
                        </button>
                      </article>
                    ))}
                  </div>
                )}

                <form className="form-stack mt-lg" onSubmit={salvarBloqueio}>
                  <h3 className="form-title">Novo bloqueio</h3>
                  <label>
                    Início
                    <input
                      type="datetime-local"
                      required
                      value={inicioBloqueio}
                      onChange={(e) => setInicioBloqueio(e.target.value)}
                    />
                  </label>
                  <label>
                    Fim
                    <input
                      type="datetime-local"
                      required
                      value={fimBloqueio}
                      onChange={(e) => setFimBloqueio(e.target.value)}
                    />
                  </label>
                  <label>
                    Motivo
                    <input maxLength={255} value={motivo} onChange={(e) => setMotivo(e.target.value)} />
                  </label>
                  <button className="btn btn-primary" type="submit">
                    Bloquear
                  </button>
                </form>
              </section>
            </div>

            <section className="panel mt-lg">
              <h2 className="panel-title">Horários livres</h2>
              <form className="form-stack" onSubmit={consultarLivres}>
                <div className="form-row">
                  <label>
                    Serviço oferecido
                    <select value={ofertaId} onChange={(e) => setOfertaId(e.target.value)}>
                      <option value="">Selecione</option>
                      {ofertas.map((o) => (
                        <option key={o.id} value={o.id}>
                          {o.servicoNome} ({o.duracaoEfetivaMinutos} min)
                        </option>
                      ))}
                    </select>
                  </label>
                  <label>
                    Data
                    <input
                      type="date"
                      required
                      value={dataConsulta}
                      onChange={(e) => setDataConsulta(e.target.value)}
                    />
                  </label>
                </div>
                <button className="btn btn-primary" type="submit" disabled={!ofertaId}>
                  Consultar slots
                </button>
              </form>

              {livres && (
                <div className="slots-livres mt-lg">
                  <p className="count">
                    {livres.horarios.length} horários livres · duração {livres.duracaoMinutos} min
                  </p>
                  {livres.horarios.length === 0 ? (
                    <p className="state">Nenhum horário livre nesta data.</p>
                  ) : (
                    <div className="chip-row">
                      {livres.horarios.map((h) => (
                        <span className="time-chip" key={h}>
                          {new Date(h).toLocaleTimeString('pt-BR', {
                            hour: '2-digit',
                            minute: '2-digit',
                          })}
                        </span>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </section>
          </>
        )}
      </StateBlock>
    </main>
  );
}
