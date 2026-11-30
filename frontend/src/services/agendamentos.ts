import type { HorarioLivreResponse, PageResponse, Usuario } from '../types';
import type {
  Agendamento,
  AvaliacoesResumo,
  ClienteResumo,
  OfertaPublica,
  StatusAgendamento,
} from '../types/agendamento';
import { request } from './api';

/** De quem é a lista: do cliente, do profissional ou de um estabelecimento. */
export type Origem =
  | { tipo: 'cliente' }
  | { tipo: 'profissional' }
  | { tipo: 'estabelecimento'; id: number };

function caminhoDaLista(origem: Origem) {
  if (origem.tipo === 'cliente') return '/agendamentos/me';
  if (origem.tipo === 'profissional') return '/profissionais/me/agendamentos';
  return `/estabelecimentos/${origem.id}/agendamentos`;
}

export const agendamentoApi = {
  ofertasDoServico: (servicoId: number) =>
    request<OfertaPublica[]>(`/servicos/${servicoId}/profissionais`),
  criar: (data: { profissionalServicoId: number; inicio: string; observacao?: string | null }) =>
    request<Agendamento>('/agendamentos', { method: 'POST', body: JSON.stringify(data) }),
  listar: (
    origem: Origem,
    filtros: { status?: StatusAgendamento | ''; inicio?: string; fim?: string; page?: number }
  ) => {
    const query = new URLSearchParams({ page: String(filtros.page ?? 0), size: '10' });
    if (filtros.status) query.set('status', filtros.status);
    if (filtros.inicio) query.set('inicio', filtros.inicio);
    if (filtros.fim) query.set('fim', filtros.fim);
    return request<PageResponse<Agendamento>>(`${caminhoDaLista(origem)}?${query}`);
  },
  horariosParaReagendar: (id: number, data: string) =>
    request<HorarioLivreResponse>(`/agendamentos/${id}/horarios-livres?data=${data}`),
  confirmar: (id: number) =>
    request<Agendamento>(`/agendamentos/${id}/confirmar`, { method: 'PATCH' }),
  concluir: (id: number) =>
    request<Agendamento>(`/agendamentos/${id}/concluir`, { method: 'PATCH' }),
  cancelar: (id: number, motivo: string) =>
    request<Agendamento>(`/agendamentos/${id}/cancelar`, {
      method: 'PATCH',
      body: JSON.stringify({ motivo: motivo || null }),
    }),
  reagendar: (id: number, inicio: string) =>
    request<Agendamento>(`/agendamentos/${id}/reagendar`, {
      method: 'PATCH',
      body: JSON.stringify({ inicio }),
    }),
  avaliar: (id: number, nota: number, comentario: string) =>
    request<unknown>(`/agendamentos/${id}/avaliacoes`, {
      method: 'POST',
      body: JSON.stringify({ nota, comentario: comentario || null }),
    }),
};

export const avaliacaoApi = {
  doEstabelecimento: (id: number) =>
    request<AvaliacoesResumo>(`/estabelecimentos/${id}/avaliacoes?page=0&size=10`),
};

export const clienteApi = {
  meuPerfil: () => request<Usuario>('/auth/me'),
  atualizar: (data: { nome: string; telefone: string }) =>
    request<Usuario>('/auth/me', { method: 'PATCH', body: JSON.stringify(data) }),
  doEstabelecimento: (id: number) =>
    request<ClienteResumo[]>(`/estabelecimentos/${id}/clientes`),
};
