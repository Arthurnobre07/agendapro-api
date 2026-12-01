import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Avaliacoes } from '../components/Avaliacoes';
import { PageHeader } from '../components/PageHeader';
import { StateBlock } from '../components/StateBlock';
import {
  estabelecimentoApi,
  estabelecimentoPublicoApi,
  servicoApi
} from '../services/api';
import type { Estabelecimento, Servico, Vinculo } from '../types';

export function EstabelecimentoDetalhePage() {
  const { id } = useParams();
  const estabelecimentoId = Number(id);
  const [est, setEst] = useState<Estabelecimento | null>(null);
  const [servicos, setServicos] = useState<Servico[]>([]);
  const [profissionais, setProfissionais] = useState<Vinculo[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!Number.isFinite(estabelecimentoId)) return;
    (async () => {
      setLoading(true);
      setError('');
      try {
        const [e, s, p] = await Promise.all([
          estabelecimentoPublicoApi.buscar(estabelecimentoId),
          servicoApi.listar(estabelecimentoId),
          estabelecimentoApi.listarProfissionais(estabelecimentoId),
        ]);
        setEst(e);
        setServicos(s);
        setProfissionais(p);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Falha ao carregar detalhes.');
      } finally {
        setLoading(false);
      }
    })();
  }, [estabelecimentoId]);

  return (
    <main className="shell page-body">
      <PageHeader
        eyebrow="ESTABELECIMENTO"
        title={est?.nome ?? 'Detalhes'}
        description={est?.descricao ?? undefined}
        actions={
          <Link className="btn btn-ghost" to="/">
            Voltar
          </Link>
        }
      />

      <StateBlock loading={loading} error={error}>
        <div className="grid-2">
          <section className="panel">
            <h2 className="panel-title">Informações</h2>
            <p className="page-desc">{est?.endereco || 'Endereço não informado'}</p>
            <p className="page-desc">{est?.telefone || 'Telefone não informado'}</p>
          </section>
          <section className="panel">
            <h2 className="panel-title">Equipe</h2>
            {profissionais.length === 0 ? (
              <p className="state">Nenhum profissional ativo.</p>
            ) : (
              <ul className="simple-list">
                {profissionais.map((p) => (
                  <li key={p.id}>
                    <strong>{p.profissionalNome}</strong>
                    <span>{p.profissionalEmail}</span>
                  </li>
                ))}
              </ul>
            )}
          </section>
        </div>

        <section className="panel mt-lg">
          <h2 className="panel-title">Serviços</h2>
          {servicos.length === 0 ? (
            <p className="state">Nenhum serviço publicado.</p>
          ) : (
            <div className="cards">
              {servicos.map((s) => (
                <article className="place-card" key={s.id}>
                  <div className="place-icon">◎</div>
                  <div>
                    <h3>{s.nome}</h3>
                    <p>
                      {s.categoriaNome} · R$ {Number(s.preco).toFixed(2)} · {s.duracaoMinutos} min
                    </p>
                    <small>{s.descricao || 'Sem descrição'}</small>
                    <div className="card-actions">
                      <Link
                        className="btn btn-sm"
                        to={`/estabelecimentos/${estabelecimentoId}/agendar/${s.id}`}
                      >
                        Agendar
                      </Link>
                    </div>
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>

        <Avaliacoes estabelecimentoId={estabelecimentoId} />
      </StateBlock>
    </main>
  );
}
