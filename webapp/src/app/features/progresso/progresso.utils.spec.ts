import { describe, expect, it } from 'vitest';

import { Disciplina } from '../../core/models/api.models';
import { agruparDisciplinasPorSemestre, calcularResumoProgresso } from './progresso.utils';

const DISCIPLINAS: Disciplina[] = [
  { id: 1, nome: 'Algoritmos', semestreSugerido: 1, cargaHoraria: 80 },
  { id: 2, nome: 'Cálculo I', semestreSugerido: 1, cargaHoraria: 60 },
  { id: 3, nome: 'Estruturas de Dados', semestreSugerido: 2, cargaHoraria: 80 },
  { id: 4, nome: 'Banco de Dados', semestreSugerido: 3, cargaHoraria: 60 },
];

describe('progresso.utils', () => {
  it('agrupa disciplinas ordenadas por semestre e calcula conclusao do grupo', () => {
    const grupos = agruparDisciplinasPorSemestre(DISCIPLINAS, new Set([1, 2]));

    expect(grupos.map((g) => g.semestre)).toEqual([1, 2, 3]);
    expect(grupos[0].todasConcluidas).toBe(true);
    expect(grupos[0].concluidas).toBe(2);
    expect(grupos[1].todasConcluidas).toBe(false);
  });

  it('filtra disciplinas pelo termo de busca ignorando maiusculas', () => {
    const grupos = agruparDisciplinasPorSemestre(DISCIPLINAS, new Set([3]), 'dados');

    expect(grupos).toHaveLength(2);
    expect(grupos[0].disciplinas.map((d) => d.id)).toEqual([3]);
    expect(grupos[1].disciplinas.map((d) => d.id)).toEqual([4]);
  });

  it('calcula resumo percentual e carga horaria concluida', () => {
    const resumo = calcularResumoProgresso(DISCIPLINAS, new Set([1, 3]));

    expect(resumo).toEqual({
      totalDisciplinas: 4,
      concluidas: 2,
      percentual: 50,
      cargaHorariaTotal: 280,
      cargaHorariaConcluida: 160,
    });
  });
});
