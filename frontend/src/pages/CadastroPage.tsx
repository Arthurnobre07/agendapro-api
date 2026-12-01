import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { AuthLayout, AuthSwitch } from '../components/AuthLayout';
import { useAuth } from '../context/AuthContext';

export function CadastroPage() {
  const { cadastrar } = useAuth();
  const navigate = useNavigate();

  const [nome, setNome] = useState('');
  const [email, setEmail] = useState('');
  const [telefone, setTelefone] = useState('');
  const [senha, setSenha] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      await cadastrar({ nome, email, senha, telefone: telefone || undefined });
      navigate('/', { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Falha no cadastro.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <AuthLayout>
      <section className="panel auth-panel">
        <p className="eyebrow">COMEÇAR</p>
        <h1>Criar conta</h1>
        <p className="page-desc">Cadastre-se para administrar estabelecimentos ou atuar como profissional.</p>

        <form className="form-stack" onSubmit={onSubmit}>
          <label>
            Nome
            <input required maxLength={120} value={nome} onChange={(e) => setNome(e.target.value)} />
          </label>
          <label>
            E-mail
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="email"
            />
          </label>
          <label>
            Telefone
            <input maxLength={30} value={telefone} onChange={(e) => setTelefone(e.target.value)} />
          </label>
          <label>
            Senha
            <input
              type="password"
              required
              minLength={8}
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
              autoComplete="new-password"
            />
          </label>

          {error && (
            <div className="error" role="alert">
              {error}
            </div>
          )}

          <button className="btn btn-primary auth-submit" type="submit" disabled={loading}>
            {loading ? 'Criando...' : 'Criar conta'}
          </button>
        </form>

        <AuthSwitch prompt="Já tem conta?" to="/login" label="Entrar" />
      </section>
    </AuthLayout>
  );
}
