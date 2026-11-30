import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import {
  AuthResponse,
  AuthUser,
  CadastroRequest,
  LoginRequest,
  Papel,
  canAdminUsuarios,
  canGerirOferta,
  canIndexarDocumentos,
  isAluno,
  isCoordenacao,
  isDev,
  isProfessor,
  labelPapel,
} from './auth.models';

const SESSION_KEY = 'malhaai.session';

interface StoredSession {
  token: string;
  usuario: AuthUser;
  displayName: string | null;
}

@Injectable({ providedIn: 'root' })
export class AuthStore {
  private readonly http = inject(HttpClient);

  private readonly _token = signal<string | null>(null);
  private readonly _usuario = signal<AuthUser | null>(null);
  private readonly _displayName = signal<string | null>(null);

  readonly token = this._token.asReadonly();
  readonly usuario = this._usuario.asReadonly();
  readonly displayName = this._displayName.asReadonly();

  readonly isAuthenticated = computed(() => this._token() !== null);
  readonly papel = computed(() => this._usuario()?.papel ?? null);
  readonly papelLabel = computed(() => labelPapel(this.papel()));

  readonly isAluno = computed(() => isAluno(this.papel()));
  readonly isProfessor = computed(() => isProfessor(this.papel()));
  readonly isCoordenacao = computed(() => isCoordenacao(this.papel()));
  readonly isDev = computed(() => isDev(this.papel()));
  readonly canIndexarDocumentos = computed(() => canIndexarDocumentos(this.papel()));
  readonly canGerirOferta = computed(() => canGerirOferta(this.papel()));
  readonly canAdminUsuarios = computed(() => canAdminUsuarios(this.papel()));

  constructor() {
    this.restoreSession();
  }

  async login(request: LoginRequest): Promise<AuthResponse> {
    const response = await firstValueFrom(
      this.http.post<AuthResponse>('/api/auth/login', request),
    );
    this.applySession(response);
    return response;
  }

  async cadastro(request: CadastroRequest, nomeCompleto?: string): Promise<AuthResponse> {
    const response = await firstValueFrom(
      this.http.post<AuthResponse>('/api/auth/cadastro', {
        ...request,
        papel: 'ALUNO' satisfies Papel,
      }),
    );
    this.applySession(response, nomeCompleto);
    return response;
  }

  logout(): void {
    this._token.set(null);
    this._usuario.set(null);
    this._displayName.set(null);
    sessionStorage.removeItem(SESSION_KEY);
  }

  private applySession(response: AuthResponse, nomeCompleto?: string): void {
    this._token.set(response.token);
    this._usuario.set({
      usuarioId: response.usuarioId,
      email: response.email,
      papel: response.papel,
    });
    if (nomeCompleto?.trim()) {
      this._displayName.set(nomeCompleto.trim());
    } else if (!this._displayName()) {
      this._displayName.set(response.email.split('@')[0] ?? response.email);
    }
    this.persistSession();
  }

  private persistSession(): void {
    const token = this._token();
    const usuario = this._usuario();
    if (!token || !usuario) {
      return;
    }
    const payload: StoredSession = {
      token,
      usuario,
      displayName: this._displayName(),
    };
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(payload));
  }

  private restoreSession(): void {
    try {
      const raw = sessionStorage.getItem(SESSION_KEY);
      if (!raw) {
        return;
      }
      const parsed = JSON.parse(raw) as StoredSession;
      if (!parsed?.token || !parsed?.usuario?.usuarioId || !parsed?.usuario?.email) {
        sessionStorage.removeItem(SESSION_KEY);
        return;
      }
      this._token.set(parsed.token);
      this._usuario.set(parsed.usuario);
      this._displayName.set(
        parsed.displayName ?? parsed.usuario.email.split('@')[0] ?? parsed.usuario.email,
      );
    } catch {
      sessionStorage.removeItem(SESSION_KEY);
    }
  }
}
