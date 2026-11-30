import { describe, expect, it } from 'vitest';

import { limparTextoIa } from './texto-ia';

describe('limparTextoIa', () => {
  it('remove asteriscos, tracos de lista, travessoes e cifroes do texto', () => {
    const entrada =
      '- **REA (estudo especial)**: regras de elegibilidade — fonte: *REA — elegibilidade* e $valor.';

    expect(limparTextoIa(entrada)).toBe(
      'REA (estudo especial): regras de elegibilidade, fonte: REA, elegibilidade e valor.',
    );
  });
});
