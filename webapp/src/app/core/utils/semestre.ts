const SEMESTRE_REGEX = /^\s*(\d{4})\s*[./-]?\s*([12])\s*$/;

export const SEMESTRE_ATUAL = '2026.1';

export const SEMESTRE_PRESETS: readonly string[] = ['2025.1', '2025.2', '2026.1', '2026.2'];

export function normalizarSemestre(bruto: string | null | undefined): string | null {
  if (!bruto) {
    return null;
  }
  const match = SEMESTRE_REGEX.exec(bruto.trim());
  if (!match) {
    return null;
  }
  return `${match[1]}.${match[2]}`;
}
