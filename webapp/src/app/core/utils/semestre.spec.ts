import { normalizarSemestre } from './semestre';

describe('normalizarSemestre', () => {
  it('deve aceitar variações válidas e normalizar para YYYY.N', () => {
    expect(normalizarSemestre('2026.1')).toBe('2026.1');
    expect(normalizarSemestre('2026/2')).toBe('2026.2');
    expect(normalizarSemestre(' 2025-1 ')).toBe('2025.1');
  });

  it('deve retornar null para formatos inválidos', () => {
    expect(normalizarSemestre('')).toBeNull();
    expect(normalizarSemestre('2026.3')).toBeNull();
    expect(normalizarSemestre('abc')).toBeNull();
  });
});
