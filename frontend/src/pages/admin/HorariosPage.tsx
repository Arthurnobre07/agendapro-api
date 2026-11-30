import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';
import { AdminNav } from '../../components/AdminNav';
import { PageHeader } from '../../components/PageHeader';
import { StateBlock } from '../../components/StateBlock';
import {
  bloqueioApi,
  disponibilidadeApi,
  estabelecimentoApi,
} from '../../services/api';
import type {
  BloqueioHorario,
  DiaSemana,
  Disponibilidade,
  Estabelecimento,
  Vinculo,
} from '../../types';
import { DIAS_SEMANA } from '../../types';

export function HorariosPage() {
  const { id } = useParams();
  const estabelecimentoId = Number(id);

  const [estabelecimento, setEstabelecimento] = useState<Estabelecimento | null>(null);
  const [equipe, setEquipe] = useState<Vinculo[]>([]);
  const [vinculoId, setVinculoId] = useState('');
  const [disponibilidades, setDisponibilidades] = useState<Disponibilidade[]>([]);
  const [bloqueios, setBloqueios] = useState<BloqueioHorario[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');

  const [diaSemana, setDiaSemana] = useState<DiaSemana>('SEGUNDA');
  const [horaInicio, setHoraInicio] = useState('09:00');
  const [horaFim, setHoraFim] = useState('12:00');
  const [inicioBloqueio, setInicioBloqueio] = useState('');
  const [fimBloqueio, setFimBloqueio] = useState('');
  const [motivo, setMotivo] = useState('');

  const profissionalNome = useMemo(
    () => equipe.find((v) => String(v.id) === vinculoId)?.profissionalNome ?? '',
    [equipe, vinculoId]
  );

  async function carregarBase() {
    setLoading(true);
    setError('');
    try {
      const [est, profissionais] = await Promise.all([
        estabelecimentoApi.buscar(estabelecimentoId),
        estabelecimentoApi.listarProfissionais(estabelecimentoId),
      ]);
      setEstabelecimento(est);
      setEquipe(profissionais);
      if (!vinculoId && profissionais[0]) {
        setVinculoId(String(profissionais[0].id));
      }
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Falha ao carregar horários.');
    } finally {
      setLoading(false);
    }
  }

  async function carregarAgenda(idVinculo: string) {
    if (!idVinculo) return;
    try {
      const [disp, bloq] = await Promise.all([
        disponibilidadeApi.listar(Number(idVinculo)),
        bloqueioApi.listar(Number(idVinculo)),
      ]);
      setDisponibilidades(disp);
      setBloqueios(bloq);
    } catch (e) {
      setMsg(e instanceof Error ? e.message : 'Falha ao carregar agenda do profissional.');
    }
  }

  useEffect(() => {
    if (!Number.isFinite(estabelecimentoId)) return;
    void carregarBase();
  }, [estabelecimentoId]);

  useEffect(() => {
    if (vinculoId) void carregarAgenda(vinculoId);
  }, [vinculoId]);

  async function criarDisponibilidade(e: FormEvent) {
    e.preventDefault();
    setMsg('');
    try {
      await disponibilidadeApi.criar(Number(vinculoId), {
        diaSemana,
        horaInicio: `${horaInicio}:00`.slice(0, 8),
        horaFim: `${horaFim}:00`.slice(0, 8),
      });
      setMsg('Disponibilidade adicionada.');
      await carregarAgenda(vinculoId);
    } catch (err) {
      setMsg(err instanceof Error ? err.message : 'Falha ao salvar disponibilidade.');
    }
  }

  async function criarBloqueio(e: FormEvent) {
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
      setMsg('Bloqueio criado.');
      await carregarAgenda(vinculoId);
    } catch (err) {
      setMsg(err instanceof Error ? err.message : 'Falha ao criar bloqueio.');
    }
  }

  return (
    <main className="shell page-body">
      <PageHeader
        eyebrow="GESTÃO"
        title={estabelecimento ? `Horários · ${estabelecimento.nome}` : 'Horários'}
        description="Defina disponibilidade semanal e bloqueios pontuais por profissional."
        actions={
          <Link className="btn btn-ghost" to="/painel">
            Voltar ao painel
          </Link>
        }
      />

      <AdminNav estabelecimentoId={String(estabelecimentoId)} />
      {msg && <p className="flash">{msg}</p>}

      <StateBlock loading={loading} error={error} onRetry={() => void carregarBase()}>
        <section className="panel mb-lg">
          <label className="inline-field">
            Profissional
            <select value={vinculoId} onChange={(e) => setVinculoId(e.target.value)}>
              <option value="">Selecione um vínculo ativo</option>
              {equipe.map((v) => (
                <option key={v.id} value={v.id}>
                  {v.profissionalNome}
                </option>
              ))}
            </select>
          </label>
          {equipe.length === 0 && (
            <p className="state">Cadastre e ative profissionais na aba Equipe antes de gerir horários.</p>
          )}
        </section>

        {vinculoId && (
          <div className="grid-2">
            <section className="panel">
              <h2 className="panel-title">Disponibilidade · {profissionalNome}</h2>

              <div className="week-grid" aria-label="Grade semanal">
                {DIAS_SEMANA.map((dia) => {
                  const faixas = disponibilidades.filter((d) => d.diaSemana === dia.value);
                  return (
                    <div className="week-day" key={dia.value}>
                      <strong>{dia.label}</strong>
                      {faixas.length === 0 ? (
                        <span className="muted">—</span>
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

              <form className="form-stack mt-lg" onSubmit={criarDisponibilidade}>
                <h3 className="form-title">Nova faixa</h3>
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
                    <input type="time" required value={horaFim} onChange={(e) => setHoraFim(e.target.value)} />
                  </label>
                </div>
                <button className="btn btn-primary" type="submit">
                  Adicionar disponibilidade
                </button>
              </form>
            </section>

            <section className="panel">
              <h2 className="panel-title">Bloqueios</h2>
              {bloqueios.length === 0 ? (
                <p className="state">Nenhum bloqueio cadastrado.</p>
              ) : (
                <div className="list-stack">
                  {bloqueios.map((b) => (
                    <article className="list-row" key={b.id}>
                      <div>
                        <h3>
                          {new Date(b.inicio).toLocaleString('pt-BR')} →{' '}
                          {new Date(b.fim).toLocaleString('pt-BR')}
                        </h3>
                        <p>{b.motivo || 'Sem motivo informado'}</p>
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

              <form className="form-stack mt-lg" onSubmit={criarBloqueio}>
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
                  Bloquear horário
                </button>
              </form>
            </section>
          </div>
        )}
      </StateBlock>
    </main>
  );
}
