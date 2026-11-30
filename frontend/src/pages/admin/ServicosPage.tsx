import { useEffect, useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';
import { AdminNav } from '../../components/AdminNav';
import { PageHeader } from '../../components/PageHeader';
import { StateBlock } from '../../components/StateBlock';
import { categoriaApi, estabelecimentoApi, servicoApi } from '../../services/api';
import type { CategoriaServico, Estabelecimento, Servico } from '../../types';

export function ServicosPage() {
  const { id } = useParams();
  const estabelecimentoId = Number(id);

  const [estabelecimento, setEstabelecimento] = useState<Estabelecimento | null>(null);
  const [categorias, setCategorias] = useState<CategoriaServico[]>([]);
  const [servicos, setServicos] = useState<Servico[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');

  const [catNome, setCatNome] = useState('');
  const [catDesc, setCatDesc] = useState('');
  const [servicoNome, setServicoNome] = useState('');
  const [servicoDesc, setServicoDesc] = useState('');
  const [categoriaId, setCategoriaId] = useState('');
  const [preco, setPreco] = useState('50');
  const [duracao, setDuracao] = useState('30');

  async function carregar() {
    setLoading(true);
    setError('');
    try {
      const [est, cats, servs] = await Promise.all([
        estabelecimentoApi.buscar(estabelecimentoId),
        categoriaApi.listar(estabelecimentoId),
        servicoApi.listar(estabelecimentoId),
      ]);
      setEstabelecimento(est);
      setCategorias(cats);
      setServicos(servs);
      if (!categoriaId && cats[0]) setCategoriaId(String(cats[0].id));
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Falha ao carregar serviços.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (!Number.isFinite(estabelecimentoId)) return;
    void carregar();
  }, [estabelecimentoId]);

  async function criarCategoria(e: FormEvent) {
    e.preventDefault();
    setMsg('');
    try {
      await categoriaApi.criar(estabelecimentoId, { nome: catNome, descricao: catDesc || null });
      setCatNome('');
      setCatDesc('');
      setMsg('Categoria criada.');
      await carregar();
    } catch (err) {
      setMsg(err instanceof Error ? err.message : 'Falha ao criar categoria.');
    }
  }

  async function criarServico(e: FormEvent) {
    e.preventDefault();
    setMsg('');
    try {
      await servicoApi.criar(estabelecimentoId, {
        categoriaId: Number(categoriaId),
        nome: servicoNome,
        descricao: servicoDesc || null,
        preco: Number(preco),
        duracaoMinutos: Number(duracao),
      });
      setServicoNome('');
      setServicoDesc('');
      setMsg('Serviço criado.');
      await carregar();
    } catch (err) {
      setMsg(err instanceof Error ? err.message : 'Falha ao criar serviço.');
    }
  }

  return (
    <main className="shell page-body">
      <PageHeader
        eyebrow="GESTÃO"
        title={estabelecimento ? `Serviços · ${estabelecimento.nome}` : 'Serviços'}
        description="Organize categorias e o catálogo de serviços oferecidos no estabelecimento."
        actions={
          <Link className="btn btn-ghost" to="/painel">
            Voltar ao painel
          </Link>
        }
      />

      <AdminNav estabelecimentoId={String(estabelecimentoId)} />
      {msg && <p className="flash">{msg}</p>}

      <StateBlock loading={loading} error={error} onRetry={() => void carregar()}>
        <div className="grid-2">
          <section className="panel">
            <h2 className="panel-title">Categorias</h2>
            {categorias.length === 0 ? (
              <p className="state">Nenhuma categoria cadastrada.</p>
            ) : (
              <div className="list-stack">
                {categorias.map((c) => (
                  <article className="list-row" key={c.id}>
                    <div>
                      <h3>{c.nome}</h3>
                      <p>{c.descricao || 'Sem descrição'}</p>
                    </div>
                    <button
                      type="button"
                      className="btn btn-sm btn-danger"
                      onClick={() =>
                        void categoriaApi
                          .desativar(c.id)
                          .then(carregar)
                          .catch((err: Error) => setMsg(err.message))
                      }
                    >
                      Desativar
                    </button>
                  </article>
                ))}
              </div>
            )}

            <form className="form-stack mt-lg" onSubmit={criarCategoria}>
              <h3 className="form-title">Nova categoria</h3>
              <label>
                Nome
                <input required maxLength={100} value={catNome} onChange={(e) => setCatNome(e.target.value)} />
              </label>
              <label>
                Descrição
                <textarea rows={2} maxLength={300} value={catDesc} onChange={(e) => setCatDesc(e.target.value)} />
              </label>
              <button className="btn btn-primary" type="submit">
                Criar categoria
              </button>
            </form>
          </section>

          <section className="panel">
            <h2 className="panel-title">Catálogo</h2>
            {servicos.length === 0 ? (
              <p className="state">Nenhum serviço cadastrado.</p>
            ) : (
              <div className="list-stack">
                {servicos.map((s) => (
                  <article className="list-row" key={s.id}>
                    <div>
                      <h3>{s.nome}</h3>
                      <p>
                        {s.categoriaNome} · R$ {Number(s.preco).toFixed(2)} · {s.duracaoMinutos} min
                      </p>
                      <small>{s.descricao || 'Sem descrição'}</small>
                    </div>
                    <button
                      type="button"
                      className="btn btn-sm btn-danger"
                      onClick={() =>
                        void servicoApi
                          .desativar(s.id)
                          .then(carregar)
                          .catch((err: Error) => setMsg(err.message))
                      }
                    >
                      Desativar
                    </button>
                  </article>
                ))}
              </div>
            )}

            <form className="form-stack mt-lg" onSubmit={criarServico}>
              <h3 className="form-title">Novo serviço</h3>
              <label>
                Categoria
                <select required value={categoriaId} onChange={(e) => setCategoriaId(e.target.value)}>
                  <option value="">Selecione</option>
                  {categorias.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.nome}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Nome
                <input
                  required
                  maxLength={120}
                  value={servicoNome}
                  onChange={(e) => setServicoNome(e.target.value)}
                />
              </label>
              <label>
                Descrição
                <textarea
                  rows={2}
                  maxLength={500}
                  value={servicoDesc}
                  onChange={(e) => setServicoDesc(e.target.value)}
                />
              </label>
              <div className="form-row">
                <label>
                  Preço (R$)
                  <input
                    required
                    type="number"
                    min={0}
                    step="0.01"
                    value={preco}
                    onChange={(e) => setPreco(e.target.value)}
                  />
                </label>
                <label>
                  Duração (min)
                  <input
                    required
                    type="number"
                    min={1}
                    value={duracao}
                    onChange={(e) => setDuracao(e.target.value)}
                  />
                </label>
              </div>
              <button className="btn btn-primary" type="submit" disabled={categorias.length === 0}>
                Criar serviço
              </button>
            </form>
          </section>
        </div>
      </StateBlock>
    </main>
  );
}
