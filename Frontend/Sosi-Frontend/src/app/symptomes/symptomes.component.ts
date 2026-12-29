import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api.service';
import { AuthService } from '../auth.service';
import { Cycle, Symptome } from '../models';
import { ToastService } from '../toast.service';

/** Symptômes d'un cycle : liste, ajout, suppression (CYCLE-SERVICE). Une forte intensité envoie une alerte RabbitMQ. */
@Component({
  selector: 'app-symptomes',
  imports: [FormsModule],
  template: `
    <div class="head"><h2>Symptômes</h2>
      <label class="inline">Cycle
        <select name="filtre" [ngModel]="filter()" (ngModelChange)="setFilter($event)">
          <option [ngValue]="null">Tous</option>
          @for (c of cycles(); track c.idCycle) { <option [ngValue]="c.idCycle">n° {{ c.idCycle }} ({{ c.dateDebutM }})</option> }
        </select></label></div>

    @if (!auth.canWrite()) {
      <p class="notice">Lecture seule : ajouter ou supprimer un symptôme est réservé au rôle <b>admin</b>.</p>
    }

    @if (auth.canWrite()) {
      <form class="card form" (ngSubmit)="save()">
        <h3>{{ editingId() ? 'Modifier le symptôme n° ' + editingId() : 'Nouveau symptôme' }}</h3>
        <div class="row">
          <label>Cycle
            <select name="c" [(ngModel)]="form.cycleId" required>
              @for (c of cycles(); track c.idCycle) { <option [ngValue]="c.idCycle">n° {{ c.idCycle }} ({{ c.dateDebutM }})</option> }
            </select></label>
          <label>Type
            <input name="t" list="types" [(ngModel)]="form.type" placeholder="Douleur, fatigue…" required />
            <datalist id="types">
              @for (t of types; track t) { <option [value]="t"></option> }
            </datalist></label>
          <label>Date
            <input type="date" name="d" [(ngModel)]="form.dateObservation" required /></label>
        </div>
        <label>Intensité : <b>{{ form.intensite }}</b> / 10
          <input type="range" name="i" min="1" max="10" [(ngModel)]="form.intensite" /></label>
        <p class="hint">Une intensité très élevée déclenche une alerte (message RabbitMQ vers le service Médical).</p>
        @if (formError()) { <p class="err">{{ formError() }}</p> }
        <div class="actions"><button class="btn primary" type="submit" [disabled]="busy()">{{ editingId() ? 'Enregistrer' : 'Ajouter' }}</button>
          @if (editingId()) { <button class="btn ghost" type="button" (click)="cancel()">Annuler</button> }</div>
      </form>
    }

    @if (!loading() && list().length === 0) { <p class="empty">Aucun symptôme.</p> }
    <div class="list">
      @for (s of list(); track s.idSymptome) {
        <article class="card item">
          <div class="between"><strong>{{ s.type }}</strong>
            <span class="badge" [class.ko]="s.intensite >= 8">intensité {{ s.intensite }}/10</span></div>
          <p class="dates">Cycle n° {{ s.cycleId }} · {{ s.dateObservation }}</p>
          @if (auth.canWrite()) {
            <div class="actions"><button class="btn ghost small" (click)="edit(s)">Modifier</button><button class="btn danger small" (click)="remove(s)">Supprimer</button></div>
          }
        </article>
      }
    </div>
  `,
})
export class SymptomesComponent {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);

  protected readonly types = ['Douleur', 'Crampes', 'Fatigue', 'Maux de tête', 'Nausées', 'Humeur changeante'];
  protected readonly cycles = signal<Cycle[]>([]);
  protected readonly list = signal<Symptome[]>([]);
  protected readonly filter = signal<number | null>(null);
  protected readonly loading = signal(false);
  protected readonly busy = signal(false);
  protected readonly formError = signal<string | null>(null);
  protected form = { cycleId: null as number | null, type: '', intensite: 5, dateObservation: '' };

  constructor() {
    this.api.cycles().subscribe({
      next: (c) => { this.cycles.set(c); if (c.length) this.form.cycleId = c[0].idCycle ?? null; },
      error: (e) => this.toast.fail(e),
    });
    this.reload();
  }

  protected setFilter(id: number | null): void { this.filter.set(id); this.reload(); }

  private reload(): void {
    this.loading.set(true);
    this.api.symptomes(this.filter()).subscribe({
      next: (l) => { this.list.set(l); this.loading.set(false); },
      error: (e) => { this.loading.set(false); this.toast.fail(e); },
    });
  }

  protected readonly editingId = signal<number | null>(null);

  protected save(): void {
    this.formError.set(null);
    const f = this.form;
    if (!f.cycleId || !f.type.trim() || !f.dateObservation) { this.formError.set('Cycle, type et date obligatoires.'); return; }
    const body: Symptome = { cycleId: f.cycleId, type: f.type.trim(), intensite: Number(f.intensite), dateObservation: f.dateObservation };
    const id = this.editingId();
    this.busy.set(true);
    (id ? this.api.updateSymptome(id, body) : this.api.createSymptome(body)).subscribe({
      next: () => { this.busy.set(false); this.toast.ok(id ? 'Symptôme modifié.' : 'Symptôme ajouté.'); this.cancel(); this.reload(); },
      error: (e) => { this.busy.set(false); this.toast.fail(e); },
    });
  }

  protected edit(s: Symptome): void {
    this.editingId.set(s.idSymptome ?? null);
    this.form = { cycleId: s.cycleId, type: s.type, intensite: s.intensite, dateObservation: s.dateObservation };
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  protected cancel(): void {
    this.editingId.set(null);
    this.form = { cycleId: this.cycles()[0]?.idCycle ?? null, type: '', intensite: 5, dateObservation: '' };
    this.formError.set(null);
  }

  protected remove(s: Symptome): void {
    if (!s.idSymptome || !confirm('Supprimer ce symptôme ?')) return;
    this.api.deleteSymptome(s.idSymptome).subscribe({
      next: () => { this.toast.ok('Symptôme supprimé.'); this.reload(); },
      error: (e) => this.toast.fail(e),
    });
  }
}
