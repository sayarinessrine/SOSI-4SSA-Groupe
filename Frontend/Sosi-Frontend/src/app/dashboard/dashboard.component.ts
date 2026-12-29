import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { environment } from '../../environments/environment';
import { ApiService } from '../api.service';
import { ENDPOINTS, Endpoint } from '../endpoints';

interface Result { state: 'loading' | 'ok' | 'error'; code?: number; data?: unknown; message?: string; }

/** Accueil : un GET vers chaque microservice, pour montrer que le front communique avec tous. */
@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  template: `
    <section class="card">
      <h2>Liens vers les microservices</h2>
      <p class="hint">Définis dans <code>src/environments/environment.ts</code> et redirigés par <code>proxy.conf.json</code> (développement) ou <code>nginx.conf</code> (Docker).</p>
      <div class="kv">
        <div><span>API Gateway</span><code>{{ env.gatewayUrl }}</code> → <code>http://api-gateway:8087</code></div>
        <div><span>Keycloak</span><code>{{ env.keycloakUrl }}</code> → <code>http://keycloak:8180</code></div>
      </div>
    </section>

    <div class="head"><h2>Communication avec les services (GET)</h2>
      <button class="btn ghost small" (click)="loadAll()">Tout actualiser</button></div>

    <div class="grid">
      @for (e of endpoints; track e.key) {
        @let r = results()[e.key];
        <section class="card">
          <div class="between"><h3>{{ e.title }}</h3>
            @if (r?.state === 'ok') { <span class="badge ok">{{ r?.code }} OK</span> }
            @if (r?.state === 'error') { <span class="badge ko">{{ r?.code }}</span> }
            @if (r?.state === 'loading') { <span class="badge">…</span> }
          </div>
          <p class="hint"><code>GET {{ e.path }}</code></p>
          <p class="hint">Service : {{ e.service }}</p>
          <a class="btn ghost small" [routerLink]="e.route">Ouvrir</a>
          @if (r?.state === 'error') { <p class="err">{{ r?.message }}</p> }
          @if (r?.state === 'ok') {
            @if (count(r?.data) !== null) { <p class="count">{{ count(r?.data) }} élément(s)</p> }
            @if (count(r?.data) !== 0) {
              <details><summary>Voir la réponse JSON</summary><pre>{{ pretty(r?.data) }}</pre></details>
            }
          }
        </section>
      }
    </div>
  `,
})
export class DashboardComponent {
  private readonly api = inject(ApiService);
  protected readonly env = environment;
  protected readonly endpoints = ENDPOINTS;
  protected readonly results = signal<Record<string, Result>>({});

  constructor() { this.loadAll(); }

  protected loadAll(): void { this.endpoints.forEach((e) => this.load(e)); }

  private load(e: Endpoint): void {
    this.set(e.key, { state: 'loading' });
    this.api.get(e.path).subscribe({
      next: (r) => this.set(e.key, { state: 'ok', code: r.status, data: r.body }),
      error: (err: HttpErrorResponse) => this.set(e.key, { state: 'error', code: err.status, message: this.explain(err.status) }),
    });
  }

  protected count(d: unknown): number | null { return Array.isArray(d) ? d.length : null; }
  protected pretty(d: unknown): string { return JSON.stringify(d, null, 2); }
  private set(key: string, r: Result): void { this.results.update((all) => ({ ...all, [key]: r })); }
  private explain(s: number): string {
    return s === 0 ? 'Gateway inaccessible.' : s === 401 ? 'Non authentifié.' : s === 403 ? 'Accès refusé pour votre rôle.'
      : s === 503 ? 'Service indisponible (non enregistré dans Eureka ?).' : 'Erreur ' + s + '.';
  }
}
