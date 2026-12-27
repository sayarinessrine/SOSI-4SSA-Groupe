import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Evolution, Prediction, Questionnaire } from './models';

@Injectable({ providedIn: 'root' })
export class WellnessApiService {
  private readonly http = inject(HttpClient);
  private readonly endpoint = '/api/bien-etre';
  private readonly headers = new HttpHeaders({ 'X-User-Id': 'utilisateur-test' });

  myPredictions(): Observable<Prediction[]> {
    return this.http.get<Prediction[]>(`${this.endpoint}/predictions/mes`, {
      headers: this.headers,
    });
  }

  evolution(): Observable<Evolution> {
    return this.http.get<Evolution>(`${this.endpoint}/predictions/mes/evolution`, {
      headers: this.headers,
    });
  }

  prediction(id: number): Observable<Prediction> {
    return this.http.get<Prediction>(`${this.endpoint}/predictions/${id}`, {
      headers: this.headers,
    });
  }

  submitQuestionnaire(questionnaire: Questionnaire): Observable<Prediction> {
    return this.http.post<Prediction>(`${this.endpoint}/questionnaires`, questionnaire, {
      headers: this.headers,
    });
  }
}
