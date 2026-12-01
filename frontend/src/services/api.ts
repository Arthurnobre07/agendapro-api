import type {
  BloqueioHorario,
  BloqueioHorarioRequest,
  CategoriaServico,
  CategoriaServicoRequest,
  ConviteRequest,
  Disponibilidade,
  DisponibilidadeRequest,
  Estabelecimento,
  EstabelecimentoRequest,
  HorarioLivreResponse,
  LoginResponse,
  PageResponse,
  Profissional,
  ProfissionalRequest,
  ProfissionalServico,
  ProfissionalServicoRequest,
  ProfissionalServicoUpdateRequest,
  Servico,
  ServicoRequest,
  Usuario,
  Vinculo,
} from '../types';

const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api';

let authToken: string | null = null;

export function setAuthToken(token: string | null) {
  authToken = token;
}

export async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(init?.headers as Record<string, string> | undefined),
  };

  if (authToken) {
    headers.Authorization = `Bearer ${authToken}`;
  }

  let response: Response;
  try {
    response = await fetch(`${API_URL}${path}`, {
      ...init,
      headers,
    });
  } catch {
    throw new Error(
      `Não foi possível conectar à API em ${API_URL}. Verifique se o backend está rodando (porta 8080).`
    );
  }

  if (!response.ok) {
    const body = await response.json().catch(() => null);
    throw new Error(body?.mensagem ?? `Erro HTTP ${response.status}`);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

export const authApi = {
  cadastrar: (data: {
    nome: string;
    email: string;
    senha: string;
    telefone?: string | null;
  }) =>
      request<Usuario>('/usuarios/proprietarios', {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  login: (email: string, senha: string) =>
    request<LoginResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, senha }),
    }),
};

export const estabelecimentoApi = {
  listar: (nome = '') =>
    request<PageResponse<Estabelecimento>>(
      `/estabelecimentos?nome=${encodeURIComponent(nome)}&page=0&size=20&sort=nome,asc`
    ),
  buscar: (id: number) => request<Estabelecimento>(`/estabelecimentos/${id}`),
  criar: (data: EstabelecimentoRequest) =>
    request<Estabelecimento>('/estabelecimentos', {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  atualizar: (id: number, data: EstabelecimentoRequest) =>
    request<Estabelecimento>(`/estabelecimentos/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    }),
  desativar: (id: number) =>
    request<void>(`/estabelecimentos/${id}`, {
      method: 'DELETE',
    }),
  listarDoProprietario: (email: string) =>
    request<PageResponse<Estabelecimento>>(
      `/estabelecimentos/proprietario?email=${encodeURIComponent(email)}&page=0&size=50&sort=nome,asc`
    ),
  listarProfissionais: (id: number) =>
    request<Vinculo[]>(`/estabelecimentos/${id}/profissionais`),
};

export const estabelecimentoPublicoApi = {
  listar: (nome = '') =>
    request<PageResponse<Estabelecimento>>(
      `/public/estabelecimentos?nome=${encodeURIComponent(nome)}&page=0&size=20&sort=nome,asc`
    ),

  buscar: (id: number) =>
    request<Estabelecimento>(`/public/estabelecimentos/${id}`),
};

export const profissionalApi = {
  cadastrarMe: (data: ProfissionalRequest) =>
    request<Profissional>('/profissionais/me', {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  meuPerfil: () => request<Profissional>('/profissionais/me'),
  atualizarMe: (data: ProfissionalRequest) =>
    request<Profissional>('/profissionais/me', {
      method: 'PUT',
      body: JSON.stringify(data),
    }),
  buscar: (id: number) => request<Profissional>(`/profissionais/${id}`),
  listarConvites: () => request<Vinculo[]>('/profissionais/me/convites'),
  listarVinculosAtivos: () => request<Vinculo[]>('/profissionais/me/vinculos'),
};

export const vinculoApi = {
  convidar: (estabelecimentoId: number, data: ConviteRequest) =>
    request<Vinculo>(`/estabelecimentos/${estabelecimentoId}/convites`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  solicitar: (estabelecimentoId: number) =>
    request<Vinculo>(`/estabelecimentos/${estabelecimentoId}/solicitacoes`, {
      method: 'POST',
    }),
  listarSolicitacoes: (estabelecimentoId: number) =>
    request<Vinculo[]>(`/estabelecimentos/${estabelecimentoId}/solicitacoes`),
  aceitar: (id: number) =>
    request<Vinculo>(`/vinculos/${id}/aceitar`, { method: 'PATCH' }),
  recusar: (id: number) =>
    request<Vinculo>(`/vinculos/${id}/recusar`, { method: 'PATCH' }),
  aprovar: (id: number) =>
    request<Vinculo>(`/vinculos/${id}/aprovar`, { method: 'PATCH' }),
  recusarSolicitacao: (id: number) =>
    request<Vinculo>(`/vinculos/${id}/recusar-solicitacao`, { method: 'PATCH' }),
  encerrar: (id: number) =>
    request<Vinculo>(`/vinculos/${id}/encerrar`, { method: 'PATCH' }),
};

export const categoriaApi = {
  criar: (estabelecimentoId: number, data: CategoriaServicoRequest) =>
    request<CategoriaServico>(`/estabelecimentos/${estabelecimentoId}/categorias`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  listar: (estabelecimentoId: number) =>
    request<CategoriaServico[]>(`/estabelecimentos/${estabelecimentoId}/categorias`),
  atualizar: (id: number, data: CategoriaServicoRequest) =>
    request<CategoriaServico>(`/categorias/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    }),
  desativar: (id: number) =>
    request<void>(`/categorias/${id}`, { method: 'DELETE' }),
};

export const servicoApi = {
  criar: (estabelecimentoId: number, data: ServicoRequest) =>
    request<Servico>(`/estabelecimentos/${estabelecimentoId}/servicos`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  listar: (estabelecimentoId: number, categoriaId?: number) => {
    const query = categoriaId != null ? `?categoriaId=${categoriaId}` : '';
    return request<Servico[]>(`/estabelecimentos/${estabelecimentoId}/servicos${query}`);
  },
  buscar: (id: number) => request<Servico>(`/servicos/${id}`),
  atualizar: (id: number, data: ServicoRequest) =>
    request<Servico>(`/servicos/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    }),
  desativar: (id: number) =>
    request<void>(`/servicos/${id}`, { method: 'DELETE' }),
};

export const profissionalServicoApi = {
  associar: (vinculoId: number, data: ProfissionalServicoRequest) =>
    request<ProfissionalServico>(`/vinculos/${vinculoId}/servicos`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  listarPorVinculo: (vinculoId: number) =>
    request<ProfissionalServico[]>(`/vinculos/${vinculoId}/servicos`),
  atualizar: (id: number, data: ProfissionalServicoUpdateRequest) =>
    request<ProfissionalServico>(`/profissional-servicos/${id}`, {
      method: 'PATCH',
      body: JSON.stringify(data),
    }),
  horariosLivres: (id: number, data: string) =>
    request<HorarioLivreResponse>(
      `/profissional-servicos/${id}/horarios-livres?data=${encodeURIComponent(data)}`
    ),
};

export const disponibilidadeApi = {
  criar: (vinculoId: number, data: DisponibilidadeRequest) =>
    request<Disponibilidade>(`/vinculos/${vinculoId}/disponibilidades`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  listar: (vinculoId: number) =>
    request<Disponibilidade[]>(`/vinculos/${vinculoId}/disponibilidades`),
  atualizar: (id: number, data: DisponibilidadeRequest) =>
    request<Disponibilidade>(`/disponibilidades/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    }),
  remover: (id: number) =>
    request<void>(`/disponibilidades/${id}`, { method: 'DELETE' }),
};

export const bloqueioApi = {
  criar: (vinculoId: number, data: BloqueioHorarioRequest) =>
    request<BloqueioHorario>(`/vinculos/${vinculoId}/bloqueios`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  listar: (vinculoId: number) =>
    request<BloqueioHorario[]>(`/vinculos/${vinculoId}/bloqueios`),
  atualizar: (id: number, data: BloqueioHorarioRequest) =>
    request<BloqueioHorario>(`/bloqueios/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    }),
  remover: (id: number) =>
    request<void>(`/bloqueios/${id}`, { method: 'DELETE' }),
};
