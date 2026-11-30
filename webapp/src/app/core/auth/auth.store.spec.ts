import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { AuthStore } from './auth.store';

describe('AuthStore', () => {
  let store: AuthStore;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    store = TestBed.inject(AuthStore);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    sessionStorage.clear();
  });

  it('deve persistir sessão após login e limpar no logout', async () => {
    const loginPromise = store.login({ email: 'aluno@uni.edu', senha: 'password123' });

    const req = httpMock.expectOne('/api/auth/login');
    expect(req.request.method).toBe('POST');
    req.flush({
      token: 'jwt-123',
      usuarioId: 'u-1',
      email: 'aluno@uni.edu',
      papel: 'ALUNO',
    });

    await loginPromise;

    expect(store.isAuthenticated()).toBe(true);
    expect(store.isAluno()).toBe(true);
    expect(store.papelLabel()).toBe('Aluno');
    expect(sessionStorage.getItem('malhaai.session')).toContain('jwt-123');

    store.logout();

    expect(store.isAuthenticated()).toBe(false);
    expect(store.usuario()).toBeNull();
    expect(sessionStorage.getItem('malhaai.session')).toBeNull();
  });

  it('deve forçar papel ALUNO no cadastro público', async () => {
    const cadastroPromise = store.cadastro(
      { email: 'novo@uni.edu', senha: 'password123', papel: 'DEV' },
      'Maria Silva',
    );

    const req = httpMock.expectOne('/api/auth/cadastro');
    expect(req.request.body.papel).toBe('ALUNO');
    req.flush({
      token: 'jwt-456',
      usuarioId: 'u-2',
      email: 'novo@uni.edu',
      papel: 'ALUNO',
    });

    await cadastroPromise;

    expect(store.displayName()).toBe('Maria Silva');
    expect(store.papel()).toBe('ALUNO');
  });
});
