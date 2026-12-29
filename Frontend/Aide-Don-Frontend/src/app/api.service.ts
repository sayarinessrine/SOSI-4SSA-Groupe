import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';
import {
  Centre, CentreRequest, Contact, Demande, DemandeRequest, Donneur, DonneurRequest, Notification, Position,
  StatutDemande, StatutUrgence, Urgence,
} from './models';

/** Tous les appels passent par l'API Gateway. Le token est ajouté par auth.interceptor.ts. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.gatewayUrl}/api/aide-don`;

  // ---- SOS ----
  sos(corps: Partial<Position> & { message: string | null }): Observable<Urgence> { return this.http.post<Urgence>(`${this.base}/urgences`, corps); }
  mesUrgences(): Observable<Urgence[]> { return this.http.get<Urgence[]>(`${this.base}/urgences/mes`); }
  urgencesActives(): Observable<Urgence[]> { return this.http.get<Urgence[]>(`${this.base}/urgences/actives`); }
  statutUrgence(id: number, statut: StatutUrgence): Observable<Urgence> { return this.http.patch<Urgence>(`${this.base}/urgences/${id}/statut`, { statut }); }

  // ---- Contacts d'urgence ----
  contacts(): Observable<Contact[]> { return this.http.get<Contact[]>(`${this.base}/contacts`); }
  creerContact(c: Contact): Observable<Contact> { return this.http.post<Contact>(`${this.base}/contacts`, c); }
  supprimerContact(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/contacts/${id}`); }

  // ---- Demandes de don ----
  demandes(statut: StatutDemande | '', region: string): Observable<Demande[]> {
    let params = new HttpParams();
    if (statut) params = params.set('statut', statut);
    if (region.trim()) params = params.set('region', region.trim());
    return this.http.get<Demande[]>(`${this.base}/demandes`, { params });
  }
  mesDemandes(): Observable<Demande[]> { return this.http.get<Demande[]>(`${this.base}/demandes/mes`); }
  creerDemande(d: DemandeRequest): Observable<Demande> { return this.http.post<Demande>(`${this.base}/demandes`, d); }
  modifierDemande(id: number, d: DemandeRequest): Observable<Demande> { return this.http.put<Demande>(`${this.base}/demandes/${id}`, d); }
  statutDemande(id: number, statut: StatutDemande): Observable<Demande> { return this.http.patch<Demande>(`${this.base}/demandes/${id}/statut`, { statut }); }
  supprimerDemande(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/demandes/${id}`); }

  // ---- Profil donneur ----
  monProfil(): Observable<Donneur> { return this.http.get<Donneur>(`${this.base}/donneurs/moi`); }
  inscrire(d: DonneurRequest): Observable<Donneur> { return this.http.post<Donneur>(`${this.base}/donneurs/moi`, d); }
  declarerDon(): Observable<Donneur> { return this.http.post<Donneur>(`${this.base}/donneurs/moi/don`, {}); }
  desinscrire(): Observable<void> { return this.http.delete<void>(`${this.base}/donneurs/moi`); }

  // ---- Centres ----
  centres(region = ''): Observable<Centre[]> {
    const params = region.trim() ? new HttpParams().set('region', region.trim()) : undefined;
    return this.http.get<Centre[]>(`${this.base}/centres`, { params });
  }
  centresProches(p: Position, rayonKm: number): Observable<Centre[]> {
    const params = new HttpParams().set('lat', p.latitude).set('lon', p.longitude).set('rayonKm', rayonKm);
    return this.http.get<Centre[]>(`${this.base}/centres/proches`, { params });
  }
  creerCentre(c: CentreRequest): Observable<Centre> { return this.http.post<Centre>(`${this.base}/centres`, c); }
  supprimerCentre(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/centres/${id}`); }

  // ---- Notifications ----
  notifications(): Observable<Notification[]> { return this.http.get<Notification[]>(`${this.base}/notifications`); }
  marquerLue(id: number): Observable<Notification> { return this.http.patch<Notification>(`${this.base}/notifications/${id}/lue`, {}); }
  supprimerNotification(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/notifications/${id}`); }
}
