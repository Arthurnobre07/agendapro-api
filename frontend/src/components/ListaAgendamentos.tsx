import { useEffect, useState } from 'react';
import { agendamentoApi, type Origem } from '../services/agendamentos';
import { STATUS_AGENDAMENTO, type Agendamento, type StatusAgendamento } from '../types/agendamento';
import { CartaoAgendamento } from './CartaoAgendamento';
import { StateBlock } from './StateBlock';

export function ListaAgendamentos({ origem }: { origem: Origem }) {
  const [items, setItems] = useState<Agendamento[]>([]);
  const [status, setStatus] = useState<StatusAgendamento | ''>('');
  const [inicio, setInicio] = useState('');
  const [fim, setFim] = useState('');
  const [page, setPage] = useState(0);
  const [temMais, setTemMais] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');
  const [versao, setVersao] = useState(0);
  const estabelecimentoId = origem.tipo === 'estabelecimento' ? origem.id : null;

  useEffect(() => {
    let ativo = true;
    setLoading(true);
    setError('');
    agendamentoApi
      .listar(origem, { status, inicio, fim, page })
      .then((r) => {
        if (!ativo) return;
        setItems(r.content);
        setTemMais(page + 1 < r.totalPages);
      })
      .catch((e: Error) => ativo && setError(e.message))
      .finally(() => ativo && setLoading(false));
    return () => {
      ativo = false;
    };
  }, [origem.tipo, estabelecimentoId, status, inicio, fim, page, versao]);

  function filtrar(aplicar: () => void) {
    aplicar();
    setPage(0);
    setMsg('');
  }

  return (
    <>
      <div className="form-row filters">
        <label className="inline-field">
          Status
          <select
            value={status}
            onChange={(e) => filtrar(() => setStatus(e.target.value as StatusAgendamento | ''))}
          >
            <option value="">Todos</option>
            {STATUS_AGENDAMENTO.map((s) => (
              <option key={s.value} value={s.value}>
                {s.label}
              </option>
            ))}
          </select>
        </label>
        <label className="inline-field">
          De
          <input type="date" value={inicio} onChange={(e) => filtrar(() => setInicio(e.target.value))} />
        </label>
        <label className="inline-field">
          Até
          <input type="date" value={fim} onChange={(e) => filtrar(() => setFim(e.target.value))} />
        </label>
      </div>

      {msg && (
        <p className="flash" role="status">
          {msg}
        </p>
      )}

      <StateBlock
        loading={loading}
        error={error}
        empty={items.length === 0}
        emptyMessage="Nenhum agendamento encontrado."
        onRetry={() => setVersao((v) => v + 1)}
      >
        <div className="list-stack">
          {items.map((item) => (
            <CartaoAgendamento
              key={item.id}
              item={item}
              equipe={origem.tipo !== 'cliente'}
              onMudou={(m) => {
                setMsg(m);
                setVersao((v) => v + 1);
              }}
            />
          ))}
        </div>
      </StateBlock>

      {(page > 0 || temMais) && (
        <div className="pager">
          <button type="button" className="btn btn-sm" disabled={page === 0} onClick={() => setPage(page - 1)}>
            Anterior
          </button>
          <span className="muted">Página {page + 1}</span>
          <button type="button" className="btn btn-sm" disabled={!temMais} onClick={() => setPage(page + 1)}>
            Próxima
          </button>
        </div>
      )}
    </>
  );
}
