import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiService } from '../api.service';
import { AuthService } from '../auth.service';
import { Cycle, Prediction } from '../models';
import { ToastService } from '../toast.service';

/** CRUD des cycles (CYCLE-SERVICE) + prédiction (REST + message RabbitMQ). */
@Component({
  selector: 'app-cycles',
  imports: [FormsModule],
  template: `
    <div class="head"><h2>Mes cycles</h2>
      <button class="btn ghost small" (click)="reload()">Actualiser</button></div>

    @if (!auth.canWrite()) {
      <p class="notice">Lecture seule : créer, modifier et supprimer sont réservés au rôle <b>admin</b> (l’API Gateway renvoie 403 sinon).</p>
    }

    @if (auth.canWrite()) {
      <form class="card form" (ngSubmit)="save()">
        <h3>{{ editingId() ? 'Modifier le cycle n° ' + editingId() : 'Nouveau cycle' }}</h3>
        <div class="row">
          <label>Utilisatrice (n°)
            <input type="number" name="u" min="1" [(ngModel)]="form.utilisatriceId" required /></label>
          <label>Début des règles
            <input type="date" name="d" [(ngModel)]="form.dateDebutM" required /></label>
          <label>Fin des règles
            <input type="date" name="f" [(ngModel)]="form.datefinM" /></label>
        </div>
        @if (formError()) { <p class="err">{{ formError() }}</p> }
        <div class="actions">
          <button class="btn primary" type="submit" [disabled]="busy()">{{ editingId() ? 'Enregistrer' : 'Ajouter' }}</button>
          @if (editingId()) { <button class="btn ghost" type="button" (click)="cancel()">Annuler</button> }
        </div>
      </form>
    }

    @if (loading()) { <p class="hint">Chargement…</p> }
    @if (!loading() && cycles().length === 0) { <p class="empty">Aucun cycle pour le moment.</p> }

    <div class="list">
      @for (c of cycles(); track c.idCycle) {
        <article class="card item">
          <div class="between">
            <strong>Cycle n° {{ c.idCycle }}</strong>
            <span class="badge">Utilisatrice {{ c.utilisatriceId }}</span>
          </div>
          <p class="dates">Du <b>{{ c.dateDebutM }}</b> au <b>{{ c.datefinM || '—' }}</b></p>
          <div class="actions">
            <button class="btn ghost small" (click)="showPrediction(c)">Voir la prédiction</button>
            @if (auth.canWrite()) {
              <button class="btn ghost small" (click)="predict(c)">Calculer</button>
              <button class="btn ghost small" (click)="edit(c)">Modifier</button>
              <button class="btn danger small" (click)="remove(c)">Supprimer</button>
            }
          </div>
          @let p = prediction();
          @if (p && p.cycleId === c.idCycle) {
            <div class="panel">
              @if (p.data) {
                <h4>Prédiction</h4>
                <div class="kv">
                  <div><span>Prochaines règles</span><b>{{ p.data.dateProchaineMenstruation }}</b></div>
                  <div><span>Ovulation</span><b>{{ p.data.dateOvulation }}</b></div>
                  <div><span>Période fertile</span><b>{{ p.data.periodeFertileDebut }} → {{ p.data.periodeFertileFin }}</b></div>
                </div>
              } @else { <p class="hint">{{ p.message }}</p> }
            </div>
          }
        </article>
      }
    </div>
  `,
})
export class CyclesComponent {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);

  protected readonly cycles = signal<Cycle[]>([]);
  protected readonly loading = signal(false);
  protected readonly busy = signal(false);
  protected readonly editingId = signal<number | null>(null);
  protected readonly formError = signal<string | null>(null);
  protected readonly prediction = signal<{ cycleId: number; data?: Prediction; message?: string } | null>(null);
  protected form = this.blank();

  constructor() { this.reload(); }

  protected reload(): void {
    this.loading.set(true);
    this.api.cycles().subscribe({
      next: (list) => { this.cycles.set(list); this.loading.set(false); },
      error: (e) => { this.loading.set(false); this.toast.fail(e); },
    });
  }

  protected save(): void {
    this.formError.set(null);
    const f = this.form;
    if (!f.utilisatriceId || !f.dateDebutM) { this.formError.set('Utilisatrice et date de début obligatoires.'); return; }
    if (f.datefinM && f.datefinM < f.dateDebutM) { this.formError.set('La fin doit être après le début.'); return; }
    const body: Cycle = { utilisatriceId: Number(f.utilisatriceId), dateDebutM: f.dateDebutM, datefinM: f.datefinM || null };
    const id = this.editingId();
    this.busy.set(true);
    (id ? this.api.updateCycle(id, body) : this.api.createCycle(body)).subscribe({
      next: () => { this.busy.set(false); this.toast.ok(id ? 'Cycle modifié.' : 'Cycle ajouté.'); this.cancel(); this.reload(); },
      error: (e) => { this.busy.set(false); this.toast.fail(e); },
    });
  }

  protected edit(c: Cycle): void {
    this.editingId.set(c.idCycle ?? null);
    this.form = { utilisatriceId: c.utilisatriceId, dateDebutM: c.dateDebutM, datefinM: c.datefinM ?? '' };
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  protected cancel(): void { this.editingId.set(null); this.form = this.blank(); this.formError.set(null); }

  protected remove(c: Cycle): void {
    if (!c.idCycle || !confirm('Supprimer le cycle n° ' + c.idCycle + ' ?')) return;
    this.api.deleteCycle(c.idCycle).subscribe({
      next: () => { this.toast.ok('Cycle supprimé.'); this.reload(); },
      error: (e) => this.toast.fail(e),
    });
  }

  protected showPrediction(c: Cycle): void {
    if (!c.idCycle) return;
    this.api.lastPrediction(c.idCycle).subscribe({
      next: (data) => this.prediction.set({ cycleId: c.idCycle!, data }),
      error: (e: HttpErrorResponse) => this.prediction.set({ cycleId: c.idCycle!, message: e.status === 404 ? 'Aucune prédiction calculée pour ce cycle.' : 'Prédiction indisponible (code ' + e.status + ').' }),
    });
  }

  protected predict(c: Cycle): void {
    if (!c.idCycle) return;
    this.api.computePrediction(c.idCycle).subscribe({
      next: (data) => { this.prediction.set({ cycleId: c.idCycle!, data }); this.toast.ok('Prédiction calculée (message envoyé dans RabbitMQ).'); },
      error: (e) => this.toast.fail(e),
    });
  }

  private blank() { return { utilisatriceId: 1 as number | null, dateDebutM: '', datefinM: '' }; }
}
