import { useState, type FormEvent } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { AuthLayout, AuthSwitch } from '../components/AuthLayout';
import { useAuth } from '../context/AuthContext';

export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const from = (location.state as { from?: string } | null)?.from ?? '/';

  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [mostrarSenha, setMostrarSenha] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      await login(email, senha);
      navigate(from === '/login' ? '/' : from, { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Falha ao entrar.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <AuthLayout>
      <section className="panel auth-panel">
        <p className="eyebrow">ENTRAR</p>
        <h1>Acesse sua conta</h1>
        <p className="page-desc">Use o e-mail e a senha para abrir os estabelecimentos.</p>

        <form className="form-stack" onSubmit={onSubmit}>
          <label>
            E-mail
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="email"
              placeholder="voce@email.com"
            />
          </label>
          <label>
            Senha
            <span className="password-field">
              <input
                type={mostrarSenha ? 'text' : 'password'}
                required
                minLength={8}
                value={senha}
                onChange={(e) => setSenha(e.target.value)}
                autoComplete="current-password"
                placeholder="Mínimo de 8 caracteres"
              />
              <button
                className="btn btn-ghost btn-xs"
                type="button"
                onClick={() => setMostrarSenha((atual) => !atual)}
                aria-pressed={mostrarSenha}
              >
                {mostrarSenha ? 'Ocultar' : 'Mostrar'}
              </button>
            </span>
          </label>

          {error && (
            <div className="error" role="alert">
              {error}
            </div>
          )}

          <button className="btn btn-primary auth-submit" type="submit" disabled={loading}>
            {loading ? 'Entrando...' : 'Entrar'}
          </button>
        </form>

        <AuthSwitch prompt="Ainda não tem conta?" to="/cadastro" label="Criar conta" />
      </section>
    </AuthLayout>
  );
}
