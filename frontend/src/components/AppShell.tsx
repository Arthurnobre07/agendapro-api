import { Link, NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function AppShell() {
  const { user, logout, token } = useAuth();

  return (
    <div className="app-root">
      <header className="topbar shell">
        <Link to="/" className="brand">
          <span className="brand-mark">A</span>
          <span>AgendaPro</span>
        </Link>

        <nav className="nav-links" aria-label="Principal">
          <NavLink to="/" end>
            Início
          </NavLink>
          {token && (
            <>
              <NavLink to="/meus-agendamentos">Meus agendamentos</NavLink>
              <NavLink to="/painel">Painel</NavLink>
              <NavLink to="/profissional">Profissional</NavLink>
            </>
          )}
        </nav>

        <div className="topbar-right">
          {token && user ? (
            <>
              <Link to="/perfil" className="user-chip">
                {user.nome}
              </Link>
              <button type="button" className="btn btn-ghost" onClick={logout}>
                Sair
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn btn-ghost">
                Entrar
              </Link>
              <Link to="/cadastro" className="btn btn-primary">
                Criar conta
              </Link>
            </>
          )}
        </div>
      </header>

      <Outlet />
    </div>
  );
}
