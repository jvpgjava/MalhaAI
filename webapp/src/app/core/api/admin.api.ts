import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { AdminCriarUsuarioRequest, AdminUsuarioResponse } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class AdminApi {
  private readonly http = inject(HttpClient);

  listarUsuarios(): Promise<AdminUsuarioResponse[]> {
    return firstValueFrom(this.http.get<AdminUsuarioResponse[]>('/api/admin/usuarios'));
  }

  criarUsuario(request: AdminCriarUsuarioRequest): Promise<AdminUsuarioResponse> {
    return firstValueFrom(this.http.post<AdminUsuarioResponse>('/api/admin/usuarios', request));
  }
}
