import { useEffect, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { PageHeader } from '../components/PageHeader';
import { StateBlock } from '../components/StateBlock';
import { useAuth } from '../context/AuthContext';
import { estabelecimentoApi, profissionalApi } from '../services/api';
import type { Estabelecimento, Profissional } from '../types';

export function PainelPage() {
  const { user } = useAuth();
  const [items, setItems] = useState<Estabelecimento[]>([]);
  const [profissional, setProfissional] = useState<Profissional | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [nome, setNome] = useState('');
  const [descricao, setDescricao] = useState('');
  const [telefone, setTelefone] = useState('');
  const [endereco, setEndereco] = useState('');
  const [saving, setSaving] = useState(false);
  const [bio, setBio] = useState('');
  const [especialidade, setEspecialidade] = useState('');
  const [profMsg, setProfMsg] = useState('');

  async function carregar() {
    if (!user) return;
    setLoading(true);
    setError('');
    try {
      const page = await estabelecimentoApi.listarDoProprietario(user.email);
      setItems(page.content);
      try {
        const perfil = await profissionalApi.meuPerfil();
        setProfissional(perfil);
      } catch {
        setProfissional(null);
      }
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Falha ao carregar o painel.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void carregar();
  }, [user]);

  async function criarEstabelecimento(e: FormEvent) {
    e.preventDefault();
    if (!user) return;
    setSaving(true);
    setError('');
    try {
      await estabelecimentoApi.criar({
        nome,
        descricao: descricao || null,
        telefone: telefone || null,
        endereco: endereco || null,
        proprietarioEmail: user.email,
      });
      setNome('');
      setDescricao('');
      setTelefone('');
      setEndereco('');
      await carregar();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Não foi possível criar o estabelecimento.');
    } finally {
      setSaving(false);
    }
  }

  async function ativarPerfilProfissional(e: FormEvent) {
    e.preventDefault();
    setProfMsg('');
    try {
      const perfil = await profissionalApi.cadastrarMe({ bio, especialidade });
      setProfissional(perfil);
      setProfMsg('Perfil profissional criado.');
    } catch (err) {
      setProfMsg(err instanceof Error ? err.message : 'Falha ao criar perfil profissional.');
    }
  }

  return (
    <main className="shell page-body">
      <PageHeader
        eyebrow="PAINEL"
        title={`Olá, ${user?.nome ?? ''}`}
        description="Gerencie estabelecimentos, equipe, serviços e horários — ou abra sua agenda profissional."
        actions={
          <>
            <Link className="btn btn-primary" to="/meus-agendamentos">
              Meus agendamentos
            </Link>
            <Link className="btn btn-ghost" to="/perfil">
              Meus dados
            </Link>
          </>
        }
      />

      <div className="grid-2">
        <section className="panel">
          <div className="section-heading compact">
            <div>
              <p className="eyebrow">ADMINISTRAÇÃO</p>
              <h2>Meus estabelecimentos</h2>
            </div>
          </div>

          <StateBlock
            loading={loading}
            error={error}
            empty={!loading && !error && items.length === 0}
            emptyMessage="Você ainda não cadastrou estabelecimentos."
            onRetry={() => void carregar()}
          >
            <div className="list-stack">
              {items.map((item) => (
                <article className="list-row" key={item.id}>
                  <div>
                    <h3>{item.nome}</h3>
                    <p>{item.descricao || 'Sem descrição'}</p>
                  </div>
                  <div className="row-actions">
                    <Link className="btn btn-sm" to={`/admin/estabelecimentos/${item.id}/equipe`}>
                      Equipe
                    </Link>
                    <Link className="btn btn-sm" to={`/admin/estabelecimentos/${item.id}/servicos`}>
                      Serviços
                    </Link>
                    <Link className="btn btn-sm" to={`/admin/estabelecimentos/${item.id}/horarios`}>
                      Horários
                    </Link>
                    <Link className="btn btn-sm" to={`/admin/estabelecimentos/${item.id}/agendamentos`}>
                      Agendamentos
                    </Link>
                  </div>
                </article>
              ))}
            </div>
          </StateBlock>

          <form className="form-stack mt-lg" onSubmit={criarEstabelecimento}>
            <h3 className="form-title">Novo estabelecimento</h3>
            <label>
              Nome
              <input required maxLength={120} value={nome} onChange={(e) => setNome(e.target.value)} />
            </label>
            <label>
              Descrição
              <textarea rows={3} maxLength={500} value={descricao} onChange={(e) => setDescricao(e.target.value)} />
            </label>
            <div className="form-row">
              <label>
                Telefone
                <input maxLength={30} value={telefone} onChange={(e) => setTelefone(e.target.value)} />
              </label>
              <label>
                Endereço
                <input maxLength={220} value={endereco} onChange={(e) => setEndereco(e.target.value)} />
              </label>
            </div>
            <button className="btn btn-primary" type="submit" disabled={saving}>
              {saving ? 'Salvando...' : 'Cadastrar estabelecimento'}
            </button>
          </form>
        </section>

        <section className="panel">
          <div className="section-heading compact">
            <div>
              <p className="eyebrow">PROFISSIONAL</p>
              <h2>Sua agenda</h2>
            </div>
          </div>

          {profissional ? (
            <div className="stack-gap">
              <div className="info-block">
                <h3>{profissional.nome}</h3>
                <p>{profissional.especialidade || 'Especialidade não informada'}</p>
                <small>{profissional.bio || 'Sem bio'}</small>
              </div>
              <Link className="btn btn-primary" to="/profissional">
                Abrir área profissional
              </Link>
              <Link className="btn btn-ghost" to="/profissional/agenda">
                Ir para agenda
              </Link>
            </div>
          ) : (
            <form className="form-stack" onSubmit={ativarPerfilProfissional}>
              <p className="page-desc">
                Ative o perfil profissional para receber convites, solicitar vínculos e montar sua agenda.
              </p>
              <label>
                Especialidade
                <input maxLength={120} value={especialidade} onChange={(e) => setEspecialidade(e.target.value)} />
              </label>
              <label>
                Bio
                <textarea rows={3} maxLength={500} value={bio} onChange={(e) => setBio(e.target.value)} />
              </label>
              {profMsg && <p className="state">{profMsg}</p>}
              <button className="btn btn-primary" type="submit">
                Ativar perfil profissional
              </button>
            </form>
          )}
        </section>
      </div>
    </main>
  );
}
