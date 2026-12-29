import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';
import { Cycle, Prediction, Symptome } from './models';

/** Tous les appels passent par l'API Gateway : <gatewayUrl><route> (le token est ajoute par l'intercepteur). */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.gatewayUrl;

  /** GET brut (avec le code HTTP) : utilise par le tableau de bord. */
  get(path: string): Observable<HttpResponse<unknown>> {
    return this.http.get<unknown>(`${this.base}${path}`, { observe: 'response' });
  }

  // ---- CYCLE-SERVICE : /api/cycles ----
  cycles(): Observable<Cycle[]> { return this.http.get<Cycle[]>(`${this.base}/api/cycles`); }
  createCycle(c: Cycle): Observable<Cycle> { return this.http.post<Cycle>(`${this.base}/api/cycles`, c); }
  updateCycle(id: number, c: Cycle): Observable<Cycle> { return this.http.put<Cycle>(`${this.base}/api/cycles/${id}`, c); }
  deleteCycle(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/api/cycles/${id}`); }
  lastPrediction(id: number): Observable<Prediction> { return this.http.get<Prediction>(`${this.base}/api/cycles/${id}/prediction`); }
  computePrediction(id: number): Observable<Prediction> { return this.http.post<Prediction>(`${this.base}/api/cycles/${id}/prediction`, {}); }

  // ---- CYCLE-SERVICE : /api/symptomes ----
  symptomes(cycleId?: number | null): Observable<Symptome[]> {
    let params = new HttpParams();
    if (cycleId) params = params.set('cycleId', cycleId);
    return this.http.get<Symptome[]>(`${this.base}/api/symptomes`, { params });
  }
  createSymptome(s: Symptome): Observable<Symptome> { return this.http.post<Symptome>(`${this.base}/api/symptomes`, s); }
  updateSymptome(id: number, s: Symptome): Observable<Symptome> { return this.http.put<Symptome>(`${this.base}/api/symptomes/${id}`, s); }
  deleteSymptome(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/api/symptomes/${id}`); }

  // ---- CYCLE-SERVICE -> AIDE-DON-SERVICE (OpenFeign) : /api/symptomes/centres ----
  centres(region?: string): Observable<Record<string, unknown>[]> {
    const suffix = region ? `/region/${encodeURIComponent(region)}` : '';
    return this.http.get<Record<string, unknown>[]>(`${this.base}/api/symptomes/centres${suffix}`);
  }
}
