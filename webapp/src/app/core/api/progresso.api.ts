import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { ProgressoRequest, ProgressoResponse } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class ProgressoApi {
  private readonly http = inject(HttpClient);

  obter(): Promise<ProgressoResponse> {
    return firstValueFrom(this.http.get<ProgressoResponse>('/api/aluno/progresso'));
  }

  salvar(disciplinasConcluidas: number[]): Promise<ProgressoResponse> {
    const payload: ProgressoRequest = { disciplinasConcluidas };
    return firstValueFrom(this.http.put<ProgressoResponse>('/api/aluno/progresso', payload));
  }
}
