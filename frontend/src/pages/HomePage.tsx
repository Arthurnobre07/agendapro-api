import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { StateBlock } from '../components/StateBlock';
import { estabelecimentoPublicoApi } from '../services/api';
import type { Estabelecimento } from '../types';

export function HomePage() {
  const [items, setItems] = useState<Estabelecimento[]>([]);
  const [nome, setNome] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  async function carregar(filtro = '') {
    setLoading(true);
    setError('');
    try {
      const page = await estabelecimentoPublicoApi.listar(filtro);
      setItems(page.content);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Não foi possível carregar os estabelecimentos.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void carregar();
  }, []);

  return (
    <main className="shell">
      <section className="hero">
        <p className="eyebrow">AGENDA DE SERVIÇOS</p>
        <h1>
          Encontre o serviço.
          <br />
          <em>Reserve seu horário.</em>
        </h1>
        <p className="intro">
          Uma plataforma para descobrir estabelecimentos e organizar seus agendamentos.
        </p>
        <form
          className="search"
          onSubmit={(e) => {
            e.preventDefault();
            void carregar(nome);
          }}
        >
          <input
            aria-label="Buscar estabelecimento"
            value={nome}
            onChange={(e) => setNome(e.target.value)}
            placeholder="Buscar por nome do estabelecimento"
          />
          <button type="submit">Buscar</button>
        </form>
      </section>

      <section className="results">
        <div className="section-heading">
          <div>
            <p className="eyebrow">DESCUBRA</p>
            <h2>Estabelecimentos</h2>
          </div>
          <span className="count">{items.length} encontrados</span>
        </div>

        <StateBlock
          loading={loading}
          error={error}
          empty={!loading && !error && items.length === 0}
          emptyMessage="Nenhum estabelecimento encontrado. Tente outra busca."
          loadingMessage="Carregando estabelecimentos..."
          onRetry={() => void carregar(nome)}
        >
          <div className="cards">
            {items.map((item) => (
              <article className="place-card" key={item.id}>
                <div className="place-icon">✳</div>
                <div>
                  <h3>{item.nome}</h3>
                  <p>{item.descricao || 'Estabelecimento cadastrado no AgendaPro.'}</p>
                  <small>{item.endereco || 'Endereço não informado'}</small>
                  <div className="card-actions">
                    <Link className="btn btn-sm" to={`/estabelecimentos/${item.id}`}>
                      Ver detalhes
                    </Link>
                  </div>
                </div>
              </article>
            ))}
          </div>
        </StateBlock>
      </section>

      <footer>AgendaPro · Projeto acadêmico e produto em desenvolvimento</footer>
    </main>
  );
}
