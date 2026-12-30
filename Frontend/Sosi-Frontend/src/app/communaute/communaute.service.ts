import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  Commentaire, Groupe, GroupeForm, Membre, Publication, Recommandation, Regles, Signalement, Theme, TypeReaction,
} from './communaute.models';

/** Appels vers COMMUNITY-SERVICE, toujours par l'API Gateway. Le jeton est ajouté par auth.interceptor.ts. */
@Injectable({ providedIn: 'root' })
export class CommunauteService {
  private readonly http = inject(HttpClient);
  private readonly groupes = `${environment.gatewayUrl}/api/groups`;
  private readonly posts = `${environment.gatewayUrl}/api/posts`;
  private readonly reports = `${environment.gatewayUrl}/api/reports`;

  // ---- Groupes ----
  lister(theme?: Theme | null): Observable<Groupe[]> {
    const params = theme ? new HttpParams().set('theme', theme) : undefined;
    return this.http.get<Groupe[]>(this.groupes, { params });
  }
  groupe(id: string): Observable<Groupe> { return this.http.get<Groupe>(`${this.groupes}/${id}`); }
  creer(g: GroupeForm): Observable<Groupe> { return this.http.post<Groupe>(this.groupes, g); }
  modifier(id: string, g: GroupeForm): Observable<Groupe> { return this.http.put<Groupe>(`${this.groupes}/${id}`, g); }
  changerStatut(id: string, statut: Groupe['statut']): Observable<Groupe> { return this.http.patch<Groupe>(`${this.groupes}/${id}/statut`, { statut }); }
  supprimer(id: string): Observable<void> { return this.http.delete<void>(`${this.groupes}/${id}`); }
  recommandes(): Observable<Recommandation> { return this.http.get<Recommandation>(`${this.groupes}/recommandes`); }
  regles(): Observable<Regles> { return this.http.get<Regles>(`${this.groupes}/regles`); }

  // ---- Membres ----
  rejoindre(id: string): Observable<Membre> { return this.http.post<Membre>(`${this.groupes}/${id}/join`, null); }
  membres(id: string): Observable<Membre[]> { return this.http.get<Membre[]>(`${this.groupes}/${id}/members`); }
  retirer(id: string, utilisateur: string): Observable<void> { return this.http.delete<void>(`${this.groupes}/${id}/members/${encodeURIComponent(utilisateur)}`); }

  // ---- Publications ----
  publications(groupeId: string): Observable<Publication[]> { return this.http.get<Publication[]>(`${this.groupes}/${groupeId}/posts`); }
  publier(groupeId: string, titre: string, contenu: string): Observable<Publication> { return this.http.post<Publication>(this.posts, { groupeId, titre, contenu }); }
  modifierPublication(id: string, titre: string, contenu: string): Observable<Publication> { return this.http.put<Publication>(`${this.posts}/${id}`, { titre, contenu }); }
  supprimerPublication(id: string): Observable<void> { return this.http.delete<void>(`${this.posts}/${id}`); }

  // ---- Commentaires et réactions ----
  commentaires(id: string): Observable<Commentaire[]> { return this.http.get<Commentaire[]>(`${this.posts}/${id}/comments`); }
  commenter(id: string, contenu: string): Observable<Commentaire> { return this.http.post<Commentaire>(`${this.posts}/${id}/comments`, { contenu }); }
  supprimerCommentaire(id: string, commentaireId: string): Observable<void> { return this.http.delete<void>(`${this.posts}/${id}/comments/${commentaireId}`); }
  reagir(id: string, type: TypeReaction): Observable<unknown> { return this.http.put(`${this.posts}/${id}/reactions`, { type }); }
  retirerReaction(id: string): Observable<void> { return this.http.delete<void>(`${this.posts}/${id}/reactions`); }

  // ---- Signalements ----
  signaler(publicationId: string, motif: string): Observable<Signalement> { return this.http.post<Signalement>(this.reports, { publicationId, motif }); }
  signalements(statut?: Signalement['statut']): Observable<Signalement[]> {
    const params = statut ? new HttpParams().set('statut', statut) : undefined;
    return this.http.get<Signalement[]>(this.reports, { params });
  }
  decider(id: string, accepte: boolean): Observable<Signalement> { return this.http.patch<Signalement>(`${this.reports}/${id}`, { accepte }); }
}
