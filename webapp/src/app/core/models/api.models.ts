export type {
  AdminCriarUsuarioRequest,
  AdminUsuarioResponse,
  AuthResponse,
  AuthUser,
  CadastroRequest,
  LoginRequest,
  Papel,
} from '../auth/auth.models';

export type MotivoRea = 'NAO_OFERTADA' | 'CONFLITO_HORARIO';

export type ModoOrientacao = 'INICIANTE' | 'PRIORIDADE';

export interface Disciplina {
  id: number;
  nome: string;
  semestreSugerido: number;
  cargaHoraria: number;
}

export interface DisciplinaRequest {
  nome: string;
  semestreSugerido: number;
  cargaHoraria: number;
}

export interface PreRequisitoRequest {
  disciplinaId: number;
  preRequisitoId: number;
}

export interface PreRequisitoResponse {
  id: number;
  disciplinaId: number;
  preRequisitoId: number;
}

export interface Aresta {
  preRequisitoId: number;
  disciplinaId: number;
}

export interface GrafoResponse {
  disciplinas: Disciplina[];
  arestas: Aresta[];
}

export interface CaminhoCriticoResponse {
  semestreMinimoPorDisciplina: Record<string, number>;
  totalSemestres: number;
  caminhoCriticoIds: number[];
}

export interface CaminhoResponse {
  caminho: number[];
}

export interface ProgressoResponse {
  usuarioId: string;
  disciplinasConcluidas: number[];
}

export interface ProgressoRequest {
  disciplinasConcluidas: number[];
}

export interface ElegibilidadeRea {
  disciplinaId: number;
  motivo: MotivoRea;
}

export interface OfertaRequest {
  disciplinaId: number;
  semestre: string;
  vagas: number;
  ofertada: boolean;
}

export interface OfertaResponse {
  id: number;
  disciplinaId: number;
  semestre: string;
  vagas: number;
  ofertada: boolean;
}

export interface ExplicacaoResponse {
  explicacao: string;
}

export interface DisciplinaOrientacao {
  nome: string;
  porqueNessaOrdem: string;
  sobre: string;
}

export interface OrientacaoEstruturada {
  resumo: string;
  ordemSugerida: string[];
  disciplinas: DisciplinaOrientacao[];
  proximosPassos: string[];
  alertas: string[];
  estruturado: boolean;
}

export interface OrientacaoRequest {
  semestre: string;
  destinoPrioridadeId?: number | null;
}

export interface OrientacaoResponse {
  semestre: string;
  modo: ModoOrientacao;
  destinoId: number | null;
  caminhoIds: number[];
  caminhoNomes: string[];
  proximasOfertadasIds: number[];
  proximasOfertadasNomes: string[];
  primeiraDisciplinaId: number | null;
  primeiraDisciplinaNome: string | null;
  orientacao: OrientacaoEstruturada;
  iaDisponivel: boolean;
  roadmapIndexado: boolean;
}

export interface FonteDocumento {
  documentoId: number;
  titulo: string;
  trecho: string;
  similaridade: number;
}

export interface PerguntaResponse {
  resposta: string;
  fontes: FonteDocumento[];
}

export interface IndexacaoResponse {
  chunksIndexados: number;
}
