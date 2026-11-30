import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import {
  CaminhoCriticoResponse,
  CaminhoResponse,
  Disciplina,
  DisciplinaRequest,
  ExplicacaoResponse,
  GrafoResponse,
  OrientacaoRequest,
  OrientacaoResponse,
  PreRequisitoRequest,
  PreRequisitoResponse,
} from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class GrafoApi {
  private readonly http = inject(HttpClient);

  getGrafo(semestre?: string): Promise<GrafoResponse> {
    let params = new HttpParams();
    if (semestre) {
      params = params.set('semestre', semestre);
    }
    return firstValueFrom(this.http.get<GrafoResponse>('/api/grafo', { params }));
  }

  getCaminhoCritico(semestre?: string, considerarProgresso = true): Promise<CaminhoCriticoResponse> {
    let params = new HttpParams().set('considerarProgresso', String(considerarProgresso));
    if (semestre) {
      params = params.set('semestre', semestre);
    }
    return firstValueFrom(
      this.http.get<CaminhoCriticoResponse>('/api/grafo/caminho-critico', { params }),
    );
  }

  getCaminho(destino: number, origem?: number, semestre?: string): Promise<CaminhoResponse> {
    let params = new HttpParams().set('destino', String(destino));
    if (origem !== undefined) {
      params = params.set('origem', String(origem));
    }
    if (semestre) {
      params = params.set('semestre', semestre);
    }
    return firstValueFrom(this.http.get<CaminhoResponse>('/api/grafo/caminho', { params }));
  }

  orientar(request: OrientacaoRequest): Promise<OrientacaoResponse> {
    return firstValueFrom(this.http.post<OrientacaoResponse>('/api/grafo/orientacao', request));
  }

  getExplicacao(disciplinaId: number, semestre?: string): Promise<ExplicacaoResponse> {
    let params = new HttpParams();
    if (semestre) {
      params = params.set('semestre', semestre);
    }
    return firstValueFrom(
      this.http.get<ExplicacaoResponse>(`/api/explicacao/${disciplinaId}`, { params }),
    );
  }

  criarDisciplina(request: DisciplinaRequest): Promise<Disciplina> {
    return firstValueFrom(this.http.post<Disciplina>('/api/disciplinas', request));
  }

  criarPreRequisito(request: PreRequisitoRequest): Promise<PreRequisitoResponse> {
    return firstValueFrom(this.http.post<PreRequisitoResponse>('/api/pre-requisitos', request));
  }
}
