import { HttpErrorResponse } from '@angular/common/http';

const TECHNICAL_PATTERNS = [
  /exception/i,
  /stack\s*trace/i,
  /sql/i,
  /jdbc/i,
  /hibernate/i,
  /constraint/i,
  /java\./i,
  /org\.springframework/i,
  /localhost:\d+/i,
  /https?:\/\//i,
  /\b(onnx|pgvector|rag|llm|jwt|uuid|nullpointer|timeout|bad gateway|internal server error|erro interno)\b/i,
];

function isSafeText(text: unknown): text is string {
  if (typeof text !== 'string') {
    return false;
  }
  const trimmed = text.trim();
  if (trimmed.length < 3 || trimmed.length > 220) {
    return false;
  }
  return !TECHNICAL_PATTERNS.some((pattern) => pattern.test(trimmed));
}

export function safeErrorMessage(
  err: unknown,
  fallback: string,
  byStatus: Partial<Record<number, string>> = {},
): string {
  if (!(err instanceof HttpErrorResponse)) {
    return fallback;
  }
  const mapped = byStatus[err.status];
  if (mapped) {
    return mapped;
  }
  if (err.status === 0) {
    return 'Não foi possível conectar no momento. Verifique sua conexão e tente novamente.';
  }
  if (err.status === 401) {
    return 'Sua sessão expirou. Entre novamente para continuar.';
  }
  if (err.status === 403) {
    return 'Você não tem permissão para realizar esta ação.';
  }
  if (err.status === 408 || err.status === 504) {
    return 'A operação demorou mais do que o esperado. Tente novamente em instantes.';
  }
  if (err.status === 429) {
    return 'Muitas solicitações em sequência. Aguarde alguns segundos e tente novamente.';
  }
  if (err.status === 502 || err.status === 503) {
    return 'O serviço está temporariamente indisponível. Tente novamente em instantes.';
  }
  if (err.status >= 500) {
    return fallback;
  }
  const payload = err.error as { message?: unknown; detail?: unknown } | null;
  if (isSafeText(payload?.message)) {
    return payload.message.trim();
  }
  if (isSafeText(payload?.detail)) {
    return payload.detail.trim();
  }
  return fallback;
}
