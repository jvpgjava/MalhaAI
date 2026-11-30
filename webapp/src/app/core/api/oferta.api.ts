import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { OfertaRequest, OfertaResponse } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class OfertaApi {
  private readonly http = inject(HttpClient);

  listar(semestre: string): Promise<OfertaResponse[]> {
    const params = new HttpParams().set('semestre', semestre);
    return firstValueFrom(this.http.get<OfertaResponse[]>('/api/oferta', { params }));
  }

  listarSemestres(): Promise<string[]> {
    return firstValueFrom(this.http.get<string[]>('/api/oferta/semestres'));
  }

  salvar(request: OfertaRequest): Promise<OfertaResponse> {
    return firstValueFrom(this.http.post<OfertaResponse>('/api/oferta', request));
  }
}
