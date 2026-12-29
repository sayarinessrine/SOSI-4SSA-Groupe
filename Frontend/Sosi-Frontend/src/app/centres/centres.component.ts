import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api.service';
import { ToastService } from '../toast.service';

/** Centres d'aide : le service Cycle appelle le service Aide/Don avec OpenFeign (communication synchrone). */
@Component({
  selector: 'app-centres',
  imports: [FormsModule],
  template: `
    <div class="head"><h2>Centres d'aide</h2></div>
    <p class="hint">Données fournies par <b>AIDE-DON-SERVICE</b>, appelé par <b>CYCLE-SERVICE</b> avec OpenFeign.</p>

    <form class="card form search" (ngSubmit)="search()">
      <label>Filtrer par région
        <input name="r" [(ngModel)]="region" placeholder="ex. Tunis (vide = tous)" /></label>
      <div class="actions"><button class="btn primary" type="submit">Rechercher</button></div>
    </form>

    @if (!loading() && centres().length === 0) { <p class="empty">Aucun centre trouvé.</p> }
    <div class="grid">
      @for (c of centres(); track $index) {
        <article class="card item">
          <div class="kv">
            @for (kv of entries(c); track kv[0]) { <div><span>{{ kv[0] }}</span><b>{{ kv[1] }}</b></div> }
          </div>
        </article>
      }
    </div>
  `,
})
export class CentresComponent {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  protected readonly centres = signal<Record<string, unknown>[]>([]);
  protected readonly loading = signal(false);
  protected region = '';

  constructor() { this.search(); }

  protected search(): void {
    this.loading.set(true);
    this.api.centres(this.region.trim() || undefined).subscribe({
      next: (c) => { this.centres.set(c); this.loading.set(false); },
      error: (e) => { this.loading.set(false); this.toast.fail(e); },
    });
  }

  protected entries(c: Record<string, unknown>): [string, string][] {
    return Object.entries(c).filter(([, v]) => v !== null && v !== '').map(([k, v]) => [k, typeof v === 'object' ? JSON.stringify(v) : String(v)]);
  }
}
