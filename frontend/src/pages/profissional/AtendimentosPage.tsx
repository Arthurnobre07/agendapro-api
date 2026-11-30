import { Link } from 'react-router-dom';
import { ListaAgendamentos } from '../../components/ListaAgendamentos';
import { PageHeader } from '../../components/PageHeader';

export function AtendimentosPage() {
  return (
    <main className="shell page-body">
      <PageHeader
        eyebrow="PROFISSIONAL"
        title="Meus atendimentos"
        description="Confirme, conclua, reagende ou cancele os horários marcados com você."
        actions={
          <Link className="btn btn-ghost" to="/profissional/agenda">
            Abrir agenda
          </Link>
        }
      />
      <ListaAgendamentos origem={{ tipo: 'profissional' }} />
    </main>
  );
}
