export interface Estabelecimento {
  id: number;
  nome: string;
  descricao: string | null;
  telefone: string | null;
  endereco: string | null;
  ativo: boolean;
  proprietarioEmail: string;
  criadoEm: string;
}

export interface EstabelecimentoRequest {
  nome: string;
  descricao?: string | null;
  telefone?: string | null;
  endereco?: string | null;
  proprietarioEmail: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export type OrigemVinculo = 'CONVITE' | 'SOLICITACAO';
export type StatusVinculo = 'PENDENTE' | 'ATIVO' | 'RECUSADO' | 'ENCERRADO';
export type DiaSemana =
  | 'SEGUNDA'
  | 'TERCA'
  | 'QUARTA'
  | 'QUINTA'
  | 'SEXTA'
  | 'SABADO'
  | 'DOMINGO';

export interface Usuario {
  id: number;
  nome: string;
  email: string;
  telefone: string | null;
  ativo: boolean;
  papeis: string[];
  criadoEm: string;
}

export interface LoginResponse {
  token: string;
  tipo: string;
  expiraEm: number;
}

export interface Profissional {
  id: number;
  usuarioId: number;
  nome: string;
  email: string;
  bio: string | null;
  especialidade: string | null;
  ativo: boolean;
  criadoEm: string;
}

export interface ProfissionalRequest {
  bio?: string | null;
  especialidade?: string | null;
}

export interface Vinculo {
  id: number;
  profissionalId: number;
  profissionalNome: string;
  profissionalEmail: string;
  estabelecimentoId: number;
  estabelecimentoNome: string;
  origem: OrigemVinculo;
  status: StatusVinculo;
  criadoPorId: number;
  criadoEm: string;
  respondidoEm: string | null;
  expiraEm: string | null;
}

export interface ConviteRequest {
  profissionalEmail: string;
  expiraEm?: string | null;
}

export interface CategoriaServico {
  id: number;
  estabelecimentoId: number;
  nome: string;
  descricao: string | null;
  ativo: boolean;
  criadoEm: string;
}

export interface CategoriaServicoRequest {
  nome: string;
  descricao?: string | null;
}

export interface Servico {
  id: number;
  estabelecimentoId: number;
  categoriaId: number;
  categoriaNome: string;
  nome: string;
  descricao: string | null;
  preco: number;
  duracaoMinutos: number;
  ativo: boolean;
  criadoEm: string;
}

export interface ServicoRequest {
  categoriaId: number;
  nome: string;
  descricao?: string | null;
  preco: number;
  duracaoMinutos: number;
}

export interface ProfissionalServico {
  id: number;
  vinculoId: number;
  servicoId: number;
  servicoNome: string;
  precoBase: number;
  duracaoBaseMinutos: number;
  precoPersonalizado: number | null;
  duracaoPersonalizadaMinutos: number | null;
  precoEfetivo: number;
  duracaoEfetivaMinutos: number;
  ativo: boolean;
  criadoEm: string;
}

export interface ProfissionalServicoRequest {
  servicoId: number;
  precoPersonalizado?: number | null;
  duracaoPersonalizadaMinutos?: number | null;
}

export interface ProfissionalServicoUpdateRequest {
  precoPersonalizado?: number | null;
  duracaoPersonalizadaMinutos?: number | null;
  ativo?: boolean | null;
}

export interface Disponibilidade {
  id: number;
  vinculoId: number;
  diaSemana: DiaSemana;
  horaInicio: string;
  horaFim: string;
  ativo: boolean;
}

export interface DisponibilidadeRequest {
  diaSemana: DiaSemana;
  horaInicio: string;
  horaFim: string;
  ativo?: boolean | null;
}

export interface BloqueioHorario {
  id: number;
  vinculoId: number;
  inicio: string;
  fim: string;
  motivo: string | null;
  criadoEm: string;
}

export interface BloqueioHorarioRequest {
  inicio: string;
  fim: string;
  motivo?: string | null;
}

export interface HorarioLivreResponse {
  profissionalServicoId: number;
  duracaoMinutos: number;
  horarios: string[];
}

export const DIAS_SEMANA: { value: DiaSemana; label: string }[] = [
  { value: 'SEGUNDA', label: 'Segunda' },
  { value: 'TERCA', label: 'Terça' },
  { value: 'QUARTA', label: 'Quarta' },
  { value: 'QUINTA', label: 'Quinta' },
  { value: 'SEXTA', label: 'Sexta' },
  { value: 'SABADO', label: 'Sábado' },
  { value: 'DOMINGO', label: 'Domingo' },
];
