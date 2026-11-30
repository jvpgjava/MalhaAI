import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { IndexacaoResponse, PerguntaResponse } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class NormasApi {
  private readonly http = inject(HttpClient);

  perguntar(pergunta: string): Promise<PerguntaResponse> {
    return firstValueFrom(this.http.post<PerguntaResponse>('/api/perguntas', { pergunta }));
  }

  indexarDocumentos(): Promise<IndexacaoResponse> {
    return firstValueFrom(this.http.post<IndexacaoResponse>('/api/documentos/indexar', {}));
  }
}
