import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';

export function AuthLayout({ children }: { children: ReactNode }) {
  return (
    <div className="auth-gate">
      <aside className="auth-aside">
        <div className="brand">
          <span className="brand-mark">A</span>
          <span>AgendaPro</span>
        </div>
        <div>
          <p className="eyebrow">ACESSO</p>
          <h1>
            Entre para ver
            <br />
            os estabelecimentos.
          </h1>
          <p className="intro">
            A busca, os detalhes e a sua área ficam disponíveis depois do login.
          </p>
          <ul className="auth-points">
            <li>Estabelecimentos e serviços</li>
            <li>Agenda do profissional</li>
            <li>Gestão da equipe</li>
          </ul>
        </div>
        <p className="auth-aside-foot">AgendaPro · Projeto acadêmico</p>
      </aside>
      <main className="auth-main">
        <div className="brand auth-mobile-brand">
          <span className="brand-mark">A</span>
          <span>AgendaPro</span>
        </div>
        {children}
      </main>
    </div>
  );
}

export function AuthSwitch({
  prompt,
  to,
  label,
}: {
  prompt: string;
  to: string;
  label: string;
}) {
  return (
    <p className="auth-foot">
      {prompt} <Link to={to}>{label}</Link>
    </p>
  );
}
