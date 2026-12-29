import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';
import { DetailLink } from './services';

type Row = Record<string, unknown>;

/** Affiche le resultat d'un GET sur une route de la Gateway (liste de cartes, recherche, detail). */
@Component({
  selector: 'app-data-list',
  imports: [FormsModule],
  template: `
    <div class="head">
      <p class="hint"><code>GET {{ path() }}</code> @if (hint()) { · {{ hint() }} }</p>
      <div class="actions">
        @if (items().length > 3) {
          <input class="search" name="q" placeholder="Rechercher…" [ngModel]="filter()" (ngModelChange)="filter.set($event)" />
        }
        <button class="btn ghost small" (click)="load()">Actualiser</button>
      </div>
    </div>

    @if (state() === 'loading') { <p class="hint">Chargement…</p> }
    @if (state() === 'error') {
      <div class="card"><span class="badge ko">{{ code() }}</span> <span class="err">{{ message() }}</span></div>
    }
    @if (state() === 'ok') {
      <p class="count">{{ shown().length }} élément(s)</p>
      @if (items().length === 0) { <p class="empty">Aucune donnée pour le moment.</p> }
      <div class="grid">
        @for (row of shown(); track $index) {
          <article class="card item">
            <div class="kv">
              @for (e of entries(row); track e[0]) {
                <div>
                  <span>{{ label(e[0]) }}</span>
                  @if (isList(e[1])) {
                    <ul class="plain">@for (x of asList(e[1]); track $index) { <li>{{ show(x) }}</li> }</ul>
                  } @else { <b>{{ show(e[1]) }}</b> }
                </div>
              }
            </div>
            @if (details().length > 0 && row[idField()] !== undefined) {
              <div class="actions">
                @for (d of details(); track d.label) {
                  <button class="btn ghost small" (click)="openDetail(row, d)">{{ d.label }}</button>
                }
              </div>
              @let r = results()[key(row)];
              @if (r) {
                <div class="panel">
                  <h4>{{ r.label }}</h4>
                  @if (r.error) { <p class="err">{{ r.error }}</p> } @else { <pre>{{ pretty(r.data) }}</pre> }
                </div>
              }
            }
          </article>
        }
      </div>
    }
  `,
})
export class DataListComponent {
  readonly path = input.required<string>();
  readonly hint = input<string>('');
  readonly idField = input<string>('id');
  readonly details = input<DetailLink[]>([]);

  private readonly api = inject(ApiService);
  protected readonly state = signal<'loading' | 'ok' | 'error'>('loading');
  protected readonly code = signal<number | null>(null);
  protected readonly message = signal('');
  private readonly data = signal<unknown>(null);
  protected readonly filter = signal('');
  protected readonly results = signal<Record<string, { label: string; data?: unknown; error?: string }>>({});

  protected readonly items = computed<Row[]>(() => {
    const d = this.data();
    if (Array.isArray(d)) return d as Row[];
    return d && typeof d === 'object' ? [d as Row] : [];
  });
  protected readonly shown = computed(() => {
    const f = this.filter().trim().toLowerCase();
    return f ? this.items().filter((i) => JSON.stringify(i).toLowerCase().includes(f)) : this.items();
  });

  constructor() {
    effect(() => { this.path(); this.load(); });
  }

  protected load(): void {
    this.state.set('loading');
    this.results.set({});
    this.api.get(this.path()).subscribe({
      next: (r) => { this.data.set(r.body); this.state.set('ok'); },
      error: (e: HttpErrorResponse) => {
        this.code.set(e.status);
        this.message.set(e.status === 403 ? 'Accès refusé pour votre rôle.'
          : e.status === 401 ? 'Session expirée : reconnectez-vous.'
          : e.status === 503 ? 'Service indisponible (non enregistré dans Eureka ?).'
          : e.status === 0 ? 'Gateway inaccessible.'
          : 'Erreur ' + e.status + '.');
        this.state.set('error');
      },
    });
  }

  protected entries(row: Row): [string, unknown][] {
    return Object.entries(row).filter(([, v]) => v !== null && v !== '');
  }
  protected label(k: string): string {
    const t = k.replace(/([a-z])([A-Z])/g, '$1 $2').replace(/_/g, ' ');
    return t.charAt(0).toUpperCase() + t.slice(1);
  }
  protected isList(v: unknown): boolean { return Array.isArray(v); }
  protected asList(v: unknown): unknown[] { return v as unknown[]; }
  protected show(v: unknown): string {
    if (v === true) return 'oui';
    if (v === false) return 'non';
    return typeof v === 'object' ? JSON.stringify(v) : String(v);
  }
  protected pretty(d: unknown): string { return JSON.stringify(d, null, 2); }
  protected key(row: Row): string { return String(row[this.idField()]); }

  protected openDetail(row: Row, d: DetailLink): void {
    const k = this.key(row);
    this.api.get(d.path.replace('{id}', encodeURIComponent(k))).subscribe({
      next: (r) => this.results.update((a) => ({ ...a, [k]: { label: d.label, data: r.body } })),
      error: (e: HttpErrorResponse) => this.results.update((a) => ({ ...a, [k]: { label: d.label, error: 'Erreur ' + e.status } })),
    });
  }
}
