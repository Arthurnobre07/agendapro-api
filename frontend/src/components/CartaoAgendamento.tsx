import { useState, type FormEvent } from 'react';
import { agendamentoApi } from '../services/agendamentos';
import { STATUS_AGENDAMENTO, type Agendamento } from '../types/agendamento';
import { dataHora, moeda } from '../utils/formato';
import { SeletorHorario } from './SeletorHorario';

type Painel = 'reagendar' | 'cancelar' | 'avaliar' | null;

interface Props {
  item: Agendamento;
  /** true na visão do profissional ou do proprietário. */
  equipe: boolean;
  onMudou: (mensagem: string) => void;
}

export function CartaoAgendamento({ item, equipe, onMudou }: Props) {
  const [painel, setPainel] = useState<Painel>(null);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);
  const [novoHorario, setNovoHorario] = useState('');
  const [motivo, setMotivo] = useState('');
  const [nota, setNota] = useState(5);
  const [comentario, setComentario] = useState('');
  const [recarga, setRecarga] = useState(0);

  const emAberto = item.status === 'PENDENTE' || item.status === 'CONFIRMADO';
  const comecou = new Date(item.inicio) <= new Date();
  // O cliente só altera antes do horário; a equipe pode alterar depois.
  const podeAlterar = emAberto && (equipe || !comecou);
  const rotulo = STATUS_AGENDAMENTO.find((s) => s.value === item.status)?.label;

  function abrir(novo: Painel) {
    setError('');
    setPainel(painel === novo ? null : novo);
  }

  async function executar(acao: () => Promise<unknown>, mensagem: string) {
    setSaving(true);
    setError('');
    try {
      await acao();
      setPainel(null);
      onMudou(mensagem);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Não foi possível concluir a ação.');
      // O horário pode ter sido ocupado: busca a lista de novo.
      setRecarga((n) => n + 1);
    } finally {
      setSaving(false);
    }
  }

  function enviar(e: FormEvent, acao: () => Promise<unknown>, mensagem: string) {
    e.preventDefault();
    void executar(acao, mensagem);
  }

  return (
    <article className="booking">
      <div className="booking-head">
        <div>
          <h3>
            {item.servicoNome} <span className={`badge badge-${item.status.toLowerCase()}`}>{rotulo}</span>
          </h3>
          <p>
            {dataHora(item.inicio)} · {item.duracaoMinutos} min · {moeda(item.preco)}
          </p>
          <p>
            {item.estabelecimentoNome} · com {item.profissionalNome}
          </p>
          {equipe && (
            <p>
              Cliente: {item.clienteNome}
              {item.clienteTelefone ? ` · ${item.clienteTelefone}` : ''}
            </p>
          )}
          {item.observacao && <small>Observação: {item.observacao}</small>}
          {item.motivoCancelamento && <small>Motivo do cancelamento: {item.motivoCancelamento}</small>}
        </div>

        <div className="row-actions">
          {equipe && item.status === 'PENDENTE' && !comecou && (
            <button
              type="button"
              className="btn btn-sm"
              disabled={saving}
              onClick={() => void executar(() => agendamentoApi.confirmar(item.id), 'Agendamento confirmado.')}
            >
              Confirmar
            </button>
          )}
          {equipe && item.status === 'CONFIRMADO' && comecou && (
            <button
              type="button"
              className="btn btn-sm"
              disabled={saving}
              onClick={() => void executar(() => agendamentoApi.concluir(item.id), 'Atendimento concluído.')}
            >
              Concluir
            </button>
          )}
          {podeAlterar && (
            <>
              <button type="button" className="btn btn-sm" onClick={() => abrir('reagendar')}>
                Reagendar
              </button>
              <button type="button" className="btn btn-sm btn-danger" onClick={() => abrir('cancelar')}>
                Cancelar
              </button>
            </>
          )}
          {!equipe && item.status === 'CONCLUIDO' && !item.avaliado && (
            <button type="button" className="btn btn-sm" onClick={() => abrir('avaliar')}>
              Avaliar
            </button>
          )}
          {item.status === 'CONCLUIDO' && item.avaliado && <span className="muted">Avaliado</span>}
        </div>
      </div>

      {error && (
        <div className="error" role="alert">
          {error}
        </div>
      )}

      {painel === 'reagendar' && (
        <form
          className="form-stack booking-panel"
          onSubmit={(e) =>
            enviar(
              e,
              () => agendamentoApi.reagendar(item.id, novoHorario),
              'Reagendado. Aguarde a nova confirmação.'
            )
          }
        >
          <SeletorHorario
            chave={recarga}
            carregar={(data) => agendamentoApi.horariosParaReagendar(item.id, data)}
            selecionado={novoHorario}
            onSelecionar={setNovoHorario}
          />
          <button className="btn btn-primary" type="submit" disabled={saving || !novoHorario}>
            Confirmar novo horário
          </button>
        </form>
      )}

      {painel === 'cancelar' && (
        <form
          className="form-stack booking-panel"
          onSubmit={(e) =>
            enviar(e, () => agendamentoApi.cancelar(item.id, motivo), 'Agendamento cancelado.')
          }
        >
          <label>
            Motivo (opcional)
            <input maxLength={255} value={motivo} onChange={(e) => setMotivo(e.target.value)} />
          </label>
          <button className="btn btn-danger" type="submit" disabled={saving}>
            Confirmar cancelamento
          </button>
        </form>
      )}

      {painel === 'avaliar' && (
        <form
          className="form-stack booking-panel"
          onSubmit={(e) =>
            enviar(e, () => agendamentoApi.avaliar(item.id, nota, comentario), 'Avaliação enviada.')
          }
        >
          <label>
            Nota
            <select value={nota} onChange={(e) => setNota(Number(e.target.value))}>
              {[5, 4, 3, 2, 1].map((n) => (
                <option key={n} value={n}>
                  {'★'.repeat(n)} ({n})
                </option>
              ))}
            </select>
          </label>
          <label>
            Comentário (opcional)
            <textarea rows={3} maxLength={500} value={comentario} onChange={(e) => setComentario(e.target.value)} />
          </label>
          <button className="btn btn-primary" type="submit" disabled={saving}>
            Enviar avaliação
          </button>
        </form>
      )}
    </article>
  );
}
