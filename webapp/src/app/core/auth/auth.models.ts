export type Papel = 'ALUNO' | 'PROFESSOR' | 'COORDENACAO' | 'DEV';

export const PAPEIS: readonly Papel[] = ['ALUNO', 'PROFESSOR', 'COORDENACAO', 'DEV'];

export interface AuthUser {
  usuarioId: string;
  email: string;
  papel: Papel;
}

export interface AuthResponse {
  token: string;
  usuarioId: string;
  email: string;
  papel: Papel;
}

export interface CadastroRequest {
  email: string;
  senha: string;
  papel: Papel;
}

export interface LoginRequest {
  email: string;
  senha: string;
}

export interface AdminCriarUsuarioRequest {
  email: string;
  senha: string;
  papel: Papel;
}

export interface AdminUsuarioResponse {
  usuarioId: string;
  email: string;
  papel: Papel;
}

export function labelPapel(papel: Papel | null | undefined): string {
  switch (papel) {
    case 'ALUNO':
      return 'Aluno';
    case 'PROFESSOR':
      return 'Professor';
    case 'COORDENACAO':
      return 'Coordenação';
    case 'DEV':
      return 'Dev';
    default:
      return '';
  }
}

export function isAluno(papel: Papel | null | undefined): boolean {
  return papel === 'ALUNO';
}

export function isProfessor(papel: Papel | null | undefined): boolean {
  return papel === 'PROFESSOR';
}

export function isCoordenacao(papel: Papel | null | undefined): boolean {
  return papel === 'COORDENACAO';
}

export function isDev(papel: Papel | null | undefined): boolean {
  return papel === 'DEV';
}

export function canIndexarDocumentos(papel: Papel | null | undefined): boolean {
  return papel === 'PROFESSOR' || papel === 'COORDENACAO' || papel === 'DEV';
}

export function canGerirOferta(papel: Papel | null | undefined): boolean {
  return papel === 'COORDENACAO' || papel === 'DEV';
}

export function canAdminUsuarios(papel: Papel | null | undefined): boolean {
  return papel === 'DEV';
}
