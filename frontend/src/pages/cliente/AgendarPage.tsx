import { useEffect, useState, type FormEvent } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { PageHeader } from '../../components/PageHeader';
import { SeletorHorario } from '../../components/SeletorHorario';
import { StateBlock } from '../../components/StateBlock';
import { useAuth } from '../../context/AuthContext';
import { agendamentoApi } from '../../services/agendamentos';
import { profissionalServicoApi, servicoApi } from '../../services/api';
import type { Servico } from '../../types';
import type { OfertaPublica } from '../../types/agendamento';
import { dataHora, moeda } from '../../utils/formato';

export function AgendarPage() {
  const params = useParams();
  const estabelecimentoId = Number(params.id);
  const servicoId = Number(params.servicoId);
  const { token } = useAuth();
  const navigate = useNavigate();

  const [servico, setServico] = useState<Servico | null>(null);
  const [ofertas, setOfertas] = useState<OfertaPublica[]>([]);
  const [oferta, setOferta] = useState<OfertaPublica | null>(null);
  const [horario, setHorario] = useState('');
  const [observacao, setObservacao] = useState('');
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);
  const [recarga, setRecarga] = useState(0);

  useEffect(() => {
    setLoading(true);
    setLoadError('');
    Promise.all([servicoApi.buscar(servicoId), agendamentoApi.ofertasDoServico(servicoId)])
      .then(([s, o]) => {
        setServico(s);
        setOfertas(o);
        setOferta(o.length === 1 ? o[0] : null);
      })
      .catch((e: Error) => setLoadError(e.message))
      .finally(() => setLoading(false));
  }, [servicoId]);

  async function reservar(e: FormEvent) {
    e.preventDefault();
    if (!oferta || !horario) return;
    setSaving(true);
    setError('');
    try {
      await agendamentoApi.criar({
        profissionalServicoId: oferta.profissionalServicoId,
        inicio: horario,
        observacao: observacao || null,
      });
      navigate('/meus-agendamentos', { state: { criado: true } });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Não foi possível agendar.');
      setRecarga((n) => n + 1);
    } finally {
      setSaving(false);
    }
  }

  return (
    <main className="shell page-body">
      <PageHeader
        eyebrow="AGENDAMENTO"
        title={servico?.nome ?? 'Reservar horário'}
        description="Escolha o profissional, a data e o horário."
        actions={
          <Link className="btn btn-ghost" to={`/estabelecimentos/${estabelecimentoId}`}>
            Voltar
          </Link>
        }
      />

      <StateBlock
        loading={loading}
        error={loadError}
        empty={ofertas.length === 0}
        emptyMessage="Nenhum profissional oferece este serviço no momento."
      >
        <div className="grid-2">
          <section className="panel">
            <h2 className="panel-title">1. Profissional</h2>
            <div className="list-stack">
              {ofertas.map((o) => (
                <button
                  type="button"
                  key={o.profissionalServicoId}
                  className={
                    o.profissionalServicoId === oferta?.profissionalServicoId
                      ? 'list-row option selected'
                      : 'list-row option'
                  }
                  aria-pressed={o.profissionalServicoId === oferta?.profissionalServicoId}
                  onClick={() => {
                    setOferta(o);
                    setHorario('');
                    setError('');
                  }}
                >
                  <span>
                    <strong>{o.profissionalNome}</strong>
                    <br />
                    <span className="muted">{o.especialidade || 'Profissional'}</span>
                  </span>
                  <span>
                    {moeda(o.preco)} · {o.duracaoMinutos} min
                  </span>
                </button>
              ))}
            </div>
          </section>

          <section className="panel">
            <h2 className="panel-title">2. Data e horário</h2>
            {!oferta ? (
              <p className="state">Selecione um profissional.</p>
            ) : (
              <form className="form-stack" onSubmit={reservar}>
                <SeletorHorario
                  chave={`${oferta.profissionalServicoId}-${recarga}`}
                  carregar={(data) =>
                    profissionalServicoApi.horariosLivres(oferta.profissionalServicoId, data)
                  }
                  selecionado={horario}
                  onSelecionar={setHorario}
                />
                <label>
                  Observação (opcional)
                  <textarea
                    rows={2}
                    maxLength={500}
                    value={observacao}
                    onChange={(e) => setObservacao(e.target.value)}
                  />
                </label>
                {horario && (
                  <p className="flash">
                    {oferta.profissionalNome} · {dataHora(horario)} · {moeda(oferta.preco)}
                  </p>
                )}
                {error && (
                  <div className="error" role="alert">
                    {error}
                  </div>
                )}
                {token ? (
                  <button className="btn btn-primary" type="submit" disabled={saving || !horario}>
                    {saving ? 'Agendando...' : 'Confirmar agendamento'}
                  </button>
                ) : (
                  <Link
                    className="btn btn-primary"
                    to="/login"
                    state={{ from: `/estabelecimentos/${estabelecimentoId}/agendar/${servicoId}` }}
                  >
                    Entrar para agendar
                  </Link>
                )}
              </form>
            )}
          </section>
        </div>
      </StateBlock>
    </main>
  );
}
