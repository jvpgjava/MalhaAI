import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { ElegibilidadeRea } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class ReaApi {
  private readonly http = inject(HttpClient);

  listar(semestre?: string): Promise<ElegibilidadeRea[]> {
    let params = new HttpParams();
    if (semestre) {
      params = params.set('semestre', semestre);
    }
    return firstValueFrom(this.http.get<ElegibilidadeRea[]>('/api/aluno/rea', { params }));
  }
}
