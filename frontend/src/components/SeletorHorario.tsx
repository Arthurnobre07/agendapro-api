import { useEffect, useState } from 'react';
import type { HorarioLivreResponse } from '../types';
import { hoje, hora } from '../utils/formato';
import { StateBlock } from './StateBlock';

interface Props {
  carregar: (data: string) => Promise<HorarioLivreResponse>;
  selecionado: string;
  onSelecionar: (horario: string) => void;
  /** Mude para buscar os horários de novo (outra oferta ou após um conflito). */
  chave: string | number;
}

export function SeletorHorario({ carregar, selecionado, onSelecionar, chave }: Props) {
  const [data, setData] = useState(hoje());
  const [horarios, setHorarios] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [tentativa, setTentativa] = useState(0);

  useEffect(() => {
    let ativo = true;
    onSelecionar('');
    setError('');
    if (!data) {
      setHorarios([]);
      setLoading(false);
      return;
    }
    setLoading(true);
    carregar(data)
      .then((r) => ativo && setHorarios(r.horarios))
      .catch((e: Error) => ativo && setError(e.message))
      .finally(() => ativo && setLoading(false));
    // Ignora respostas antigas quando a data muda rápido.
    return () => {
      ativo = false;
    };
    // `carregar` e `onSelecionar` mudam a cada renderização; `chave` controla a recarga.
  }, [data, chave, tentativa]);

  return (
    <div className="stack-gap">
      <label className="inline-field">
        Data
        <input type="date" min={hoje()} value={data} onChange={(e) => setData(e.target.value)} />
      </label>
      <StateBlock
        loading={loading}
        error={error}
        empty={horarios.length === 0}
        emptyMessage="Sem horários livres nesta data. Tente outro dia."
        loadingMessage="Buscando horários..."
        onRetry={() => setTentativa((n) => n + 1)}
      >
        <div className="chip-row" role="group" aria-label="Horários livres">
          {horarios.map((h) => (
            <button
              type="button"
              key={h}
              className={h === selecionado ? 'time-chip option selected' : 'time-chip option'}
              aria-pressed={h === selecionado}
              onClick={() => onSelecionar(h)}
            >
              {hora(h)}
            </button>
          ))}
        </div>
      </StateBlock>
    </div>
  );
}
