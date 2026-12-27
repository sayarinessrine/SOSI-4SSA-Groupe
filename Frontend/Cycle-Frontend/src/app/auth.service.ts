import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../environments/environment';

interface TokenResponse {
  access_token: string;
}

const STORAGE_KEY = 'sosi_token';

/** Connexion via Keycloak (realm sosi) : on envoie l'utilisateur + mot de passe, on recoit un token JWT. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  readonly token = signal<string | null>(this.readStored());
  private readonly claims = computed(() => this.decode(this.token()));
  readonly username = computed<string | null>(() => this.claims()?.['preferred_username'] ?? null);
  /** Roles lus dans le token (realm_access, resource_access ou claim "roles"). */
  readonly roles = computed<string[]>(() => {
    const c = this.claims() ?? {};
    const all: string[] = [...(c['realm_access']?.roles ?? []), ...(c['roles'] ?? [])];
    for (const res of Object.values<any>(c['resource_access'] ?? {})) all.push(...(res?.roles ?? []));
    const clean = all.filter((r) => typeof r === 'string' && !r.startsWith('default-roles') && r !== 'offline_access' && r !== 'uma_authorization');
    return [...new Set(clean)];
  });

  readonly isAdmin = computed(() => this.roles().some((r) => r.toLowerCase() === 'admin'));

  /**
   * Afficher les boutons d'ecriture ? Oui pour admin. Si le token ne contient aucun role lisible,
   * on les affiche aussi : c'est l'API Gateway qui decide (403 si interdit).
   */
  readonly canWrite = computed(() => this.isAdmin() || this.roles().length === 0);

  login(username: string, password: string): Observable<TokenResponse> {
    const url = `${environment.keycloakUrl}/realms/${environment.realm}/protocol/openid-connect/token`;
    const body = new HttpParams()
      .set('grant_type', 'password')
      .set('client_id', environment.clientId)
      .set('username', username)
      .set('password', password);
    return this.http.post<TokenResponse>(url, body).pipe(
      tap((r) => {
        this.token.set(r.access_token);
        try { sessionStorage.setItem(STORAGE_KEY, r.access_token); } catch { /* stockage indisponible */ }
      }),
    );
  }

  logout(): void {
    this.token.set(null);
    try { sessionStorage.removeItem(STORAGE_KEY); } catch { /* stockage indisponible */ }
  }

  private readStored(): string | null {
    try {
      const t = sessionStorage.getItem(STORAGE_KEY);
      const c = this.decode(t);
      return t && c && c['exp'] * 1000 > Date.now() ? t : null;
    } catch {
      return null;
    }
  }

  private decode(token: string | null): Record<string, any> | null {
    if (!token) return null;
    try {
      const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      return JSON.parse(decodeURIComponent(escape(atob(payload))));
    } catch {
      return null;
    }
  }
}
