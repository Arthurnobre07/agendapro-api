import { useEffect, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { PageHeader } from '../../components/PageHeader';
import { StateBlock } from '../../components/StateBlock';
import {
  estabelecimentoPublicoApi,
  profissionalApi,
  vinculoApi
} from '../../services/api';
import type { Estabelecimento, Profissional, Vinculo } from '../../types';

export function ProfissionalHomePage() {
  const [perfil, setPerfil] = useState<Profissional | null>(null);
  const [convites, setConvites] = useState<Vinculo[]>([]);
  const [busca, setBusca] = useState('');
  const [resultados, setResultados] = useState<Estabelecimento[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');

  async function carregar() {
    setLoading(true);
    setError('');
    try {
      const me = await profissionalApi.meuPerfil();
      setPerfil(me);
      const lista = await profissionalApi.listarConvites();
      setConvites(lista);
    } catch (e) {
      setError(
        e instanceof Error
          ? e.message
          : 'Perfil profissional não encontrado. Ative-o no painel.'
      );
      setPerfil(null);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void carregar();
  }, []);

  async function buscarEstabelecimentos(e: FormEvent) {
    e.preventDefault();
    try {
      const page = await estabelecimentoPublicoApi.listar(busca);
      setResultados(page.content);
    } catch (err) {
      setMsg(err instanceof Error ? err.message : 'Falha na busca.');
    }
  }

  return (
    <main className="shell page-body">
      <PageHeader
        eyebrow="PROFISSIONAL"
        title="Vínculos e convites"
        description="Aceite convites, solicite vínculo a estabelecimentos e acesse sua agenda."
        actions={
          <>
            <Link className="btn btn-primary" to="/profissional/atendimentos">
              Atendimentos
            </Link>
            <Link className="btn btn-ghost" to="/profissional/agenda">
              Abrir agenda
            </Link>
          </>
        }
      />

      {msg && <p className="flash">{msg}</p>}

      <StateBlock
        loading={loading}
        error={error}
        onRetry={() => void carregar()}
        empty={!loading && !error && !perfil}
        emptyMessage="Ative o perfil profissional no painel para continuar."
      >
        {perfil && (
          <div className="grid-2">
            <section className="panel">
              <h2 className="panel-title">Convites pendentes</h2>
              {convites.length === 0 ? (
                <p className="state">Nenhum convite no momento.</p>
              ) : (
                <div className="list-stack">
                  {convites.map((c) => (
                    <article className="list-row" key={c.id}>
                      <div>
                        <h3>{c.estabelecimentoNome}</h3>
                        <p>Origem: {c.origem}</p>
                      </div>
                      <div className="row-actions">
                        <button
                          type="button"
                          className="btn btn-sm"
                          onClick={() =>
                            void vinculoApi
                              .aceitar(c.id)
                              .then(() => {
                                setMsg('Convite aceito.');
                                return carregar();
                              })
                              .catch((err: Error) => setMsg(err.message))
                          }
                        >
                          Aceitar
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm btn-danger"
                          onClick={() =>
                            void vinculoApi
                              .recusar(c.id)
                              .then(() => {
                                setMsg('Convite recusado.');
                                return carregar();
                              })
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
            </section>

            <section className="panel">
              <h2 className="panel-title">Solicitar vínculo</h2>
              <form className="form-stack" onSubmit={buscarEstabelecimentos}>
                <label>
                  Buscar estabelecimento
                  <input
                    value={busca}
                    onChange={(e) => setBusca(e.target.value)}
                    placeholder="Nome do estabelecimento"
                  />
                </label>
                <button className="btn btn-primary" type="submit">
                  Buscar
                </button>
              </form>

              <div className="list-stack mt-lg">
                {resultados.map((est) => (
                  <article className="list-row" key={est.id}>
                    <div>
                      <h3>{est.nome}</h3>
                      <p>{est.endereco || 'Endereço não informado'}</p>
                    </div>
                    <button
                      type="button"
                      className="btn btn-sm"
                      onClick={() =>
                        void vinculoApi
                          .solicitar(est.id)
                          .then(() => setMsg(`Solicitação enviada para ${est.nome}.`))
                          .catch((err: Error) => setMsg(err.message))
                      }
                    >
                      Solicitar
                    </button>
                  </article>
                ))}
              </div>
            </section>
          </div>
        )}
      </StateBlock>
    </main>
  );
}
