import { useEffect, useState, type FormEvent } from 'react';
import { PageHeader } from '../../components/PageHeader';
import { StateBlock } from '../../components/StateBlock';
import { clienteApi } from '../../services/agendamentos';

export function PerfilPage() {
  const [nome, setNome] = useState('');
  const [email, setEmail] = useState('');
  const [telefone, setTelefone] = useState('');
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    clienteApi
      .meuPerfil()
      .then((u) => {
        setNome(u.nome);
        setEmail(u.email);
        setTelefone(u.telefone ?? '');
      })
      .catch((e: Error) => setLoadError(e.message))
      .finally(() => setLoading(false));
  }, []);

  async function salvar(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setError('');
    setMsg('');
    try {
      await clienteApi.atualizar({ nome, telefone });
      setMsg('Dados atualizados.');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Não foi possível salvar.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <main className="shell page-body narrow">
      <PageHeader eyebrow="CLIENTE" title="Meus dados" />
      <section className="panel">
        <StateBlock loading={loading} error={loadError}>
          <form className="form-stack" onSubmit={salvar}>
            <label>
              Nome
              <input required maxLength={120} value={nome} onChange={(e) => setNome(e.target.value)} />
            </label>
            <label>
              E-mail
              <input value={email} disabled />
            </label>
            <label>
              Telefone
              <input maxLength={30} value={telefone} onChange={(e) => setTelefone(e.target.value)} />
            </label>
            {msg && (
              <p className="flash" role="status">
                {msg}
              </p>
            )}
            {error && (
              <div className="error" role="alert">
                {error}
              </div>
            )}
            <button className="btn btn-primary" type="submit" disabled={saving}>
              {saving ? 'Salvando...' : 'Salvar'}
            </button>
          </form>
        </StateBlock>
      </section>
    </main>
  );
}
