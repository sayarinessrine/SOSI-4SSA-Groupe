import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../environments/environment';

interface Session { username: string; roles: string[]; token: string | null; }
const CLE = 'sosi_aide_don_token';

/** Connexion par Keycloak (realm sosi) : utilisateur + mot de passe -> token JWT. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  readonly session = signal<Session | null>(this.relire());
  readonly isAdmin = computed(() => this.session()?.roles.includes('admin') ?? false);

  login(username: string, password: string): Observable<void> {
    const url = `${environment.keycloakUrl}/realms/${environment.realm}/protocol/openid-connect/token`;
    const body = new HttpParams().set('grant_type', 'password').set('client_id', environment.clientId)
      .set('username', username).set('password', password);
    return this.http.post<{ access_token: string }>(url, body).pipe(map((r) => {
      this.session.set(this.lire(r.access_token));
      sessionStorage.setItem(CLE, r.access_token);
    }));
  }

  /** Mode démo seulement : pas de mot de passe, le service ne vérifie rien. */
  loginDemo(username: string, role: 'user' | 'admin'): void {
    this.session.set({ username, roles: [role], token: null });
  }

  logout(): void {
    this.session.set(null);
    sessionStorage.removeItem(CLE);
  }

  private relire(): Session | null {
    const token = environment.demo ? null : sessionStorage.getItem(CLE);
    return token ? this.lire(token) : null;
  }

  /** Lit le nom et les rôles dans le token. Ils servent à l'affichage : c'est le serveur qui contrôle les droits. */
  private lire(token: string): Session | null {
    try {
      const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      const c = JSON.parse(new TextDecoder().decode(Uint8Array.from(atob(base64), (x) => x.charCodeAt(0))));
      if (c.exp * 1000 < Date.now()) return null;
      return { username: c.preferred_username, roles: c.resource_access?.[environment.clientId]?.roles ?? [], token };
    } catch {
      return null;
    }
  }
}
