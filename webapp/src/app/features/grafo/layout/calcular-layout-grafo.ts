import { Disciplina } from '../../../core/models/api.models';

export interface PosicaoNo {
  id: number;
  x: number;
  y: number;
}

export interface LayoutGrafoOptions {
  columnWidth?: number;
  rowHeight?: number;
  paddingX?: number;
  paddingY?: number;
}

export function calcularLayoutGrafo(
  disciplinas: readonly Disciplina[],
  options: LayoutGrafoOptions = {},
): PosicaoNo[] {
  const columnWidth = options.columnWidth ?? 200;
  const rowHeight = options.rowHeight ?? 118;
  const paddingX = options.paddingX ?? 72;
  const paddingY = options.paddingY ?? 56;

  const porSemestre = new Map<number, Disciplina[]>();
  for (const disciplina of disciplinas) {
    const lista = porSemestre.get(disciplina.semestreSugerido) ?? [];
    lista.push(disciplina);
    porSemestre.set(disciplina.semestreSugerido, lista);
  }

  for (const lista of porSemestre.values()) {
    lista.sort((a, b) => a.id - b.id || a.nome.localeCompare(b.nome));
  }

  const semestres = [...porSemestre.keys()].sort((a, b) => a - b);
  const semestreIndex = new Map(semestres.map((semestre, index) => [semestre, index]));

  return disciplinas.map((disciplina) => {
    const col = semestreIndex.get(disciplina.semestreSugerido) ?? 0;
    const naColuna = porSemestre.get(disciplina.semestreSugerido) ?? [];
    const row = naColuna.findIndex((item) => item.id === disciplina.id);
    return {
      id: disciplina.id,
      x: paddingX + col * columnWidth,
      y: paddingY + Math.max(row, 0) * rowHeight,
    };
  });
}
