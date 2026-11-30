import { HttpErrorResponse } from '@angular/common/http';

import { safeErrorMessage } from './safe-error';

describe('safeErrorMessage', () => {
  it('deve extrair detail do ProblemDetail RFC 7807 quando seguro', () => {
    const err = new HttpErrorResponse({
      status: 400,
      error: { detail: 'Ciclo detectado no grafo curricular' },
    });

    expect(safeErrorMessage(err, 'Fallback')).toBe('Ciclo detectado no grafo curricular');
  });

  it('deve ocultar mensagens técnicas internas e usar fallback', () => {
    const err = new HttpErrorResponse({
      status: 400,
      error: { message: 'org.springframework.dao.DataIntegrityViolationException: SQL error' },
    });

    expect(safeErrorMessage(err, 'Erro amigável')).toBe('Erro amigável');
  });

  it('deve ocultar jargão interno e status 500 devolvendo fallback amigável', () => {
    const err500 = new HttpErrorResponse({
      status: 500,
      error: { detail: 'Erro interno' },
    });
    const errOnnx = new HttpErrorResponse({
      status: 400,
      error: { detail: 'Falha no serviço ONNX/pgvector' },
    });

    expect(safeErrorMessage(err500, 'Não foi possível concluir a solicitação.')).toBe(
      'Não foi possível concluir a solicitação.',
    );
    expect(safeErrorMessage(errOnnx, 'Tente novamente em instantes.')).toBe(
      'Tente novamente em instantes.',
    );
  });

  it('deve priorizar mapeamento explícito por status', () => {
    const err = new HttpErrorResponse({ status: 403, error: { message: 'Acesso negado' } });

    expect(safeErrorMessage(err, 'Fallback', { 403: 'Apenas coordenação pode alterar.' })).toBe(
      'Apenas coordenação pode alterar.',
    );
  });
});
