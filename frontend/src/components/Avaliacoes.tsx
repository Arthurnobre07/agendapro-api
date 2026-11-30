import { useEffect, useState } from 'react';
import { avaliacaoApi } from '../services/agendamentos';
import type { AvaliacoesResumo } from '../types/agendamento';
import { StateBlock } from './StateBlock';

export function Avaliacoes({ estabelecimentoId }: { estabelecimentoId: number }) {
  const [resumo, setResumo] = useState<AvaliacoesResumo | null>(null);
  const [error, setError] = useState('');

  useEffect(() => {
    avaliacaoApi
      .doEstabelecimento(estabelecimentoId)
      .then(setResumo)
      .catch((e: Error) => setError(e.message));
  }, [estabelecimentoId]);

  const lista = resumo?.avaliacoes.content ?? [];

  return (
    <section className="panel mt-lg">
      <h2 className="panel-title">
        Avaliações
        {resumo?.media != null && ` · ★ ${resumo.media.toFixed(1).replace('.', ',')}`}
      </h2>
      <StateBlock
        loading={!resumo && !error}
        error={error}
        empty={lista.length === 0}
        emptyMessage="Ainda não há avaliações."
      >
        <ul className="simple-list">
          {lista.map((a) => (
            <li key={a.id}>
              <div>
                <strong aria-label={`Nota ${a.nota} de 5`}>
                  {'★'.repeat(a.nota)}
                  {'☆'.repeat(5 - a.nota)}
                </strong>
                <p className="page-desc">{a.comentario || 'Sem comentário.'}</p>
              </div>
              <span>
                {a.clienteNome} · {a.servicoNome}
              </span>
            </li>
          ))}
        </ul>
      </StateBlock>
    </section>
  );
}
