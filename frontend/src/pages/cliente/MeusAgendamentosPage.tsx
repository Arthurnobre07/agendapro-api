import { Link, useLocation } from 'react-router-dom';
import { ListaAgendamentos } from '../../components/ListaAgendamentos';
import { PageHeader } from '../../components/PageHeader';

export function MeusAgendamentosPage() {
  const location = useLocation();
  const criado = (location.state as { criado?: boolean } | null)?.criado;

  return (
    <main className="shell page-body">
      <PageHeader
        eyebrow="CLIENTE"
        title="Meus agendamentos"
        description="Acompanhe seu histórico, reagende, cancele e avalie os atendimentos."
        actions={
          <Link className="btn btn-primary" to="/">
            Novo agendamento
          </Link>
        }
      />
      {criado && (
        <p className="flash" role="status">
          Agendamento criado. Aguarde a confirmação.
        </p>
      )}
      <ListaAgendamentos origem={{ tipo: 'cliente' }} />
    </main>
  );
}
