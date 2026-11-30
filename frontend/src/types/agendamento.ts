export type StatusAgendamento = 'PENDENTE' | 'CONFIRMADO' | 'CONCLUIDO' | 'CANCELADO';

export interface Agendamento {
  id: number;
  status: StatusAgendamento;
  inicio: string;
  fim: string;
  duracaoMinutos: number;
  preco: number;
  observacao: string | null;
  motivoCancelamento: string | null;
  clienteId: number;
  clienteNome: string;
  clienteTelefone: string | null;
  profissionalServicoId: number;
  servicoNome: string;
  profissionalId: number;
  profissionalNome: string;
  estabelecimentoId: number;
  estabelecimentoNome: string;
  avaliado: boolean;
}

export interface OfertaPublica {
  profissionalServicoId: number;
  profissionalId: number;
  profissionalNome: string;
  especialidade: string | null;
  preco: number;
  duracaoMinutos: number;
}

export interface Avaliacao {
  id: number;
  agendamentoId: number;
  nota: number;
  comentario: string | null;
  clienteNome: string;
  servicoNome: string;
  profissionalNome: string;
  criadoEm: string;
}

export interface AvaliacoesResumo {
  media: number | null;
  avaliacoes: { content: Avaliacao[]; totalElements?: number };
}

export interface ClienteResumo {
  id: number;
  nome: string;
  email: string;
  telefone: string | null;
  totalAgendamentos: number;
  ultimoAgendamento: string;
}

export const STATUS_AGENDAMENTO: { value: StatusAgendamento; label: string }[] = [
  { value: 'PENDENTE', label: 'Pendente' },
  { value: 'CONFIRMADO', label: 'Confirmado' },
  { value: 'CONCLUIDO', label: 'Concluído' },
  { value: 'CANCELADO', label: 'Cancelado' },
];
