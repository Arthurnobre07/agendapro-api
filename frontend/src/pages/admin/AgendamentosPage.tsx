import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { AdminNav } from '../../components/AdminNav';
import { ListaAgendamentos } from '../../components/ListaAgendamentos';
import { PageHeader } from '../../components/PageHeader';
import { StateBlock } from '../../components/StateBlock';
import { clienteApi } from '../../services/agendamentos';
import type { ClienteResumo } from '../../types/agendamento';
import { dataHora } from '../../utils/formato';

export function AgendamentosPage() {
  const { id = '' } = useParams();
  const [clientes, setClientes] = useState<ClienteResumo[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    clienteApi
      .doEstabelecimento(Number(id))
      .then(setClientes)
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false));
  }, [id]);

  return (
    <main className="shell page-body">
      <PageHeader eyebrow="ADMINISTRAÇÃO" title="Agendamentos e clientes" />
      <AdminNav estabelecimentoId={id} />
      <ListaAgendamentos origem={{ tipo: 'estabelecimento', id: Number(id) }} />

      <section className="panel mt-lg">
        <h2 className="panel-title">Clientes</h2>
        <StateBlock
          loading={loading}
          error={error}
          empty={clientes.length === 0}
          emptyMessage="Nenhum cliente agendou ainda."
        >
          <ul className="simple-list">
            {clientes.map((c) => (
              <li key={c.id}>
                <div>
                  <strong>{c.nome}</strong>
                  <p className="page-desc">
                    {c.email}
                    {c.telefone ? ` · ${c.telefone}` : ''}
                  </p>
                </div>
                <span>
                  {c.totalAgendamentos} agendamento(s) · mais recente: {dataHora(c.ultimoAgendamento)}
                </span>
              </li>
            ))}
          </ul>
        </StateBlock>
      </section>
    </main>
  );
}
