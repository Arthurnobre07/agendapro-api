import { NavLink } from 'react-router-dom';

export function AdminNav({ estabelecimentoId }: { estabelecimentoId: string }) {
  const base = `/admin/estabelecimentos/${estabelecimentoId}`;

  return (
    <nav className="subnav" aria-label="Gestão do estabelecimento">
      <NavLink to={`${base}/equipe`}>Equipe</NavLink>
      <NavLink to={`${base}/servicos`}>Serviços</NavLink>
      <NavLink to={`${base}/horarios`}>Horários</NavLink>
      <NavLink to={`${base}/agendamentos`}>Agendamentos</NavLink>
    </nav>
  );
}
