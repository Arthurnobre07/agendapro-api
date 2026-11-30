import { Link } from 'react-router-dom';

export function NotFoundPage() {
  return (
    <main className="shell page-body narrow">
      <section className="panel auth-panel">
        <p className="eyebrow">404</p>
        <h1>Página não encontrada</h1>
        <p className="page-desc">O endereço acessado não existe neste app.</p>
        <Link className="btn btn-primary" to="/">
          Ir para o início
        </Link>
      </section>
    </main>
  );
}
