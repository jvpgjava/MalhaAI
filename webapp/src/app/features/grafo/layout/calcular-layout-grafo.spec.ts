import { Disciplina } from '../../../core/models/api.models';
import { calcularLayoutGrafo } from './calcular-layout-grafo';

describe('calcularLayoutGrafo', () => {
  it('deve posicionar disciplinas em colunas por semestre sugerido e empilhar por id', () => {
    const disciplinas: Disciplina[] = [
      { id: 3, nome: 'Programação I', semestreSugerido: 2, cargaHoraria: 90 },
      { id: 2, nome: 'Cálculo I', semestreSugerido: 1, cargaHoraria: 90 },
      { id: 1, nome: 'Introdução', semestreSugerido: 1, cargaHoraria: 60 },
    ];

    const posicoes = calcularLayoutGrafo(disciplinas, {
      columnWidth: 200,
      rowHeight: 100,
      paddingX: 50,
      paddingY: 40,
    });

    const byId = new Map(posicoes.map((p) => [p.id, p]));
    expect(byId.get(1)).toEqual({ id: 1, x: 50, y: 40 });
    expect(byId.get(2)).toEqual({ id: 2, x: 50, y: 140 });
    expect(byId.get(3)).toEqual({ id: 3, x: 250, y: 40 });
  });

  it('deve retornar array vazio para entrada vazia', () => {
    expect(calcularLayoutGrafo([])).toEqual([]);
  });
});
