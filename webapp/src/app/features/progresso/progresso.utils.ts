import { Disciplina } from '../../core/models/api.models';

export interface GrupoSemestre {
  semestre: number;
  disciplinas: Disciplina[];
  concluidas: number;
  todasConcluidas: boolean;
}

export interface ResumoProgresso {
  totalDisciplinas: number;
  concluidas: number;
  percentual: number;
  cargaHorariaTotal: number;
  cargaHorariaConcluida: number;
}

export function agruparDisciplinasPorSemestre(
  disciplinas: readonly Disciplina[],
  concluidasIds: ReadonlySet<number>,
  filtro = '',
): GrupoSemestre[] {
  const termo = filtro.trim().toLowerCase();
  const filtradas = termo
    ? disciplinas.filter((d) => d.nome.toLowerCase().includes(termo))
    : disciplinas;

  const mapa = new Map<number, Disciplina[]>();
  for (const disciplina of filtradas) {
    const lista = mapa.get(disciplina.semestreSugerido) ?? [];
    lista.push(disciplina);
    mapa.set(disciplina.semestreSugerido, lista);
  }

  return [...mapa.entries()]
    .sort((a, b) => a[0] - b[0])
    .map(([semestre, itens]) => {
      const ordenadas = [...itens].sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR'));
      const concluidas = ordenadas.filter((d) => concluidasIds.has(d.id)).length;
      return {
        semestre,
        disciplinas: ordenadas,
        concluidas,
        todasConcluidas: ordenadas.length > 0 && concluidas === ordenadas.length,
      };
    });
}

export function calcularResumoProgresso(
  disciplinas: readonly Disciplina[],
  concluidasIds: ReadonlySet<number>,
): ResumoProgresso {
  const totalDisciplinas = disciplinas.length;
  let concluidas = 0;
  let cargaHorariaTotal = 0;
  let cargaHorariaConcluida = 0;

  for (const disciplina of disciplinas) {
    cargaHorariaTotal += disciplina.cargaHoraria;
    if (concluidasIds.has(disciplina.id)) {
      concluidas += 1;
      cargaHorariaConcluida += disciplina.cargaHoraria;
    }
  }

  const percentual = totalDisciplinas > 0 ? Math.round((concluidas / totalDisciplinas) * 100) : 0;

  return {
    totalDisciplinas,
    concluidas,
    percentual,
    cargaHorariaTotal,
    cargaHorariaConcluida,
  };
}
