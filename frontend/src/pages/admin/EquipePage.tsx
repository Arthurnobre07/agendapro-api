import { useEffect, useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';
import { AdminNav } from '../../components/AdminNav';
import { PageHeader } from '../../components/PageHeader';
import { StateBlock } from '../../components/StateBlock';
import { estabelecimentoApi, profissionalServicoApi, servicoApi, vinculoApi } from '../../services/api';
import type { Estabelecimento, ProfissionalServico, Servico, Vinculo } from '../../types';

function statusClass(status: string) {
  return `badge badge-${status.toLowerCase()}`;
}

export function EquipePage() {
  const { id } = useParams();
  const estabelecimentoId = Number(id);

  const [estabelecimento, setEstabelecimento] = useState<Estabelecimento | null>(null);
  const [ativos, setAtivos] = useState<Vinculo[]>([]);
  const [solicitacoes, setSolicitacoes] = useState<Vinculo[]>([]);
  const [servicos, setServicos] = useState<Servico[]>([]);
  const [ofertas, setOfertas] = useState<ProfissionalServico[]>([]);
  const [vinculoSelecionado, setVinculoSelecionado] = useState<number | null>(null);
  const [emailConvite, setEmailConvite] = useState('');
  const [servicoId, setServicoId] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');

  async function carregar() {
    setLoading(true);
    setError('');
    try {
      const [est, equipe, sols, listaServicos] = await Promise.all([
        estabelecimentoApi.buscar(estabelecimentoId),
        estabelecimentoApi.listarProfissionais(estabelecimentoId),
        vinculoApi.listarSolicitacoes(estabelecimentoId),
        servicoApi.listar(estabelecimentoId),
      ]);
      setEstabelecimento(est);
      setAtivos(equipe);
      setSolicitacoes(sols);
      setServicos(listaServicos);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Falha ao carregar a equipe.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (!Number.isFinite(estabelecimentoId)) return;
    void carregar();
  }, [estabelecimentoId]);

  async function convidar(e: FormEvent) {
    e.preventDefault();
    setMsg('');
    try {
      await vinculoApi.convidar(estabelecimentoId, { profissionalEmail: emailConvite });
      setEmailConvite('');
      setMsg('Convite enviado.');
      await carregar();
    } catch (err) {
      setMsg(err instanceof Error ? err.message : 'Falha ao convidar.');
    }
  }

  async function carregarOfertas(vinculoId: number) {
    setVinculoSelecionado(vinculoId);
    try {
      const lista = await profissionalServicoApi.listarPorVinculo(vinculoId);
      setOfertas(lista);
    } catch (err) {
      setMsg(err instanceof Error ? err.message : 'Falha ao listar serviços do profissional.');
    }
  }

  async function associarServico(e: FormEvent) {
    e.preventDefault();
    if (!vinculoSelecionado || !servicoId) return;
    setMsg('');
    try {
      await profissionalServicoApi.associar(vinculoSelecionado, { servicoId: Number(servicoId) });
      setServicoId('');
      setMsg('Serviço associado ao profissional.');
      await carregarOfertas(vinculoSelecionado);
    } catch (err) {
      setMsg(err instanceof Error ? err.message : 'Falha ao associar serviço.');
    }
  }

  return (
    <main className="shell page-body">
      <PageHeader
        eyebrow="GESTÃO"
        title={estabelecimento?.nome ?? 'Equipe'}
        description="Convide profissionais, aprove solicitações e associe serviços à equipe."
        actions={
          <Link className="btn btn-ghost" to="/painel">
            Voltar ao painel
          </Link>
        }
      />

      <AdminNav estabelecimentoId={String(estabelecimentoId)} />

      {msg && <p className="flash">{msg}</p>}

      <StateBlock
        loading={loading}
        error={error}
        onRetry={() => void carregar()}
        loadingMessage="Carregando equipe..."
      >
        <div className="grid-2">
          <section className="panel">
            <h2 className="panel-title">Profissionais ativos</h2>
            {ativos.length === 0 ? (
              <p className="state">Nenhum profissional ativo neste estabelecimento.</p>
            ) : (
              <div className="list-stack">
                {ativos.map((v) => (
                  <article className="list-row" key={v.id}>
                    <div>
                      <h3>{v.profissionalNome}</h3>
                      <p>{v.profissionalEmail}</p>
                      <span className={statusClass(v.status)}>{v.status}</span>
                    </div>
                    <div className="row-actions">
                      <button
                        type="button"
                        className="btn btn-sm"
                        onClick={() => void carregarOfertas(v.id)}
                      >
                        Serviços
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm btn-danger"
                        onClick={() =>
                          void vinculoApi.encerrar(v.id).then(carregar).catch((err: Error) => setMsg(err.message))
                        }
                      >
                        Encerrar
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            )}

            <form className="form-stack mt-lg" onSubmit={convidar}>
              <h3 className="form-title">Convidar profissional</h3>
              <label>
                E-mail do profissional
                <input
                  type="email"
                  required
                  value={emailConvite}
                  onChange={(e) => setEmailConvite(e.target.value)}
                  placeholder="profissional@email.com"
                />
              </label>
              <button className="btn btn-primary" type="submit">
                Enviar convite
              </button>
            </form>
          </section>

          <section className="panel">
            <h2 className="panel-title">Solicitações pendentes</h2>
            {solicitacoes.length === 0 ? (
              <p className="state">Nenhuma solicitação pendente.</p>
            ) : (
              <div className="list-stack">
                {solicitacoes.map((v) => (
                  <article className="list-row" key={v.id}>
                    <div>
                      <h3>{v.profissionalNome}</h3>
                      <p>{v.profissionalEmail}</p>
                    </div>
                    <div className="row-actions">
                      <button
                        type="button"
                        className="btn btn-sm"
                        onClick={() =>
                          void vinculoApi.aprovar(v.id).then(carregar).catch((err: Error) => setMsg(err.message))
                        }
                      >
                        Aprovar
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm btn-danger"
                        onClick={() =>
                          void vinculoApi
                            .recusarSolicitacao(v.id)
                            .then(carregar)
                            .catch((err: Error) => setMsg(err.message))
                        }
                      >
                        Recusar
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            )}

            {vinculoSelecionado && (
              <div className="mt-lg">
                <h3 className="form-title">Serviços do vínculo #{vinculoSelecionado}</h3>
                {ofertas.length === 0 ? (
                  <p className="state">Nenhum serviço associado.</p>
                ) : (
                  <ul className="simple-list">
                    {ofertas.map((o) => (
                      <li key={o.id}>
                        <strong>{o.servicoNome}</strong>
                        <span>
                          R$ {o.precoEfetivo.toFixed(2)} · {o.duracaoEfetivaMinutos} min
                        </span>
                      </li>
                    ))}
                  </ul>
                )}

                <form className="form-stack" onSubmit={associarServico}>
                  <label>
                    Associar serviço
                    <select required value={servicoId} onChange={(e) => setServicoId(e.target.value)}>
                      <option value="">Selecione</option>
                      {servicos.map((s) => (
                        <option key={s.id} value={s.id}>
                          {s.nome}
                        </option>
                      ))}
                    </select>
                  </label>
                  <button className="btn btn-primary" type="submit">
                    Associar
                  </button>
                </form>
              </div>
            )}
          </section>
        </div>
      </StateBlock>
    </main>
  );
}
