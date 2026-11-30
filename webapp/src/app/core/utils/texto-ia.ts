export function limparTextoIa(bruto: string | null | undefined): string {
  if (!bruto) {
    return '';
  }
  return bruto
    .replace(/[*`$#_~]+/g, '')
    .replace(/^\s*[-•+]\s+/gm, '')
    .replace(/\s*[—–]\s*/g, ', ')
    .replace(/\s+--\s+/g, ', ')
    .replace(/[ \t]{2,}/g, ' ')
    .replace(/\n{3,}/g, '\n\n')
    .trim();
}
