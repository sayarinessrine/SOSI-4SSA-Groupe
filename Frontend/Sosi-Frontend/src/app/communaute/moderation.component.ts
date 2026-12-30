import { Component, inject, signal } from '@angular/core';
import { ToastService } from '../toast.service';
import { Signalement, dateLisible } from './communaute.models';
import { CommunauteService } from './communaute.service';

/** Signalements à traiter. Réservé au rôle admin : la Gateway et le service renvoient 403 aux autres. */
@Component({
  selector: 'app-moderation',
  template: `
    <div class="head">
      <h2>Signalements</h2>
      <button class="btn ghost small" (click)="basculer()">{{ enAttente() ? 'Voir tout' : 'Voir seulement les signalements à traiter' }}</button>
    </div>
    @if (pret() && signalements().length === 0) { <p class="empty">{{ enAttente() ? 'Aucun signalement à traiter.' : 'Aucun signalement.' }}</p> }
    <div class="list">
      @for (s of signalements(); track s.id) {
        <article class="card item">
          <div class="between"><h3>{{ s.publicationTitre }}</h3>
            <span class="badge" [class.ko]="s.publicationStatut === 'MASQUEE'" [class.ok]="s.publicationStatut === 'VISIBLE'">
              {{ s.publicationStatut === 'MASQUEE' ? 'Masquée' : 'Visible' }}</span></div>
          <p class="texte">{{ s.publicationContenu }}</p>
          <p class="hint">Signalée par {{ s.signaleurId }} le {{ date(s.dateSignalement) }} · motif : <b>{{ s.motif }}</b></p>
          @if (s.statut === 'EN_ATTENTE') {
            <div class="actions">
              <button class="btn danger small" (click)="decider(s, true)">{{ s.publicationStatut === 'MASQUEE' ? 'Garder masquée' : 'Masquer' }}</button>
              <button class="btn ghost small" (click)="decider(s, false)">{{ s.publicationStatut === 'MASQUEE' ? 'Rendre visible' : 'Rejeter le signalement' }}</button>
            </div>
          } @else { <p class="hint">Décision : {{ s.statut === 'ACCEPTE' ? 'signalement accepté' : 'signalement rejeté' }}</p> }
        </article>
      }
    </div>
  `,
})
export class ModerationComponent {
  private readonly api = inject(CommunauteService);
  private readonly toast = inject(ToastService);
  protected readonly date = dateLisible;
  protected readonly signalements = signal<Signalement[]>([]);
  protected readonly enAttente = signal(true);
  protected readonly pret = signal(false);

  constructor() { this.charger(); }

  protected basculer(): void { this.enAttente.update((v) => !v); this.charger(); }

  private charger(): void {
    this.api.signalements(this.enAttente() ? 'EN_ATTENTE' : undefined).subscribe({
      next: (s) => { this.signalements.set(s); this.pret.set(true); },
      error: (e) => this.toast.fail(e),
    });
  }

  protected decider(s: Signalement, accepte: boolean): void {
    this.api.decider(s.id, accepte).subscribe({
      next: () => { this.toast.ok(accepte ? 'Publication masquée.' : 'Signalement rejeté : la publication est visible.'); this.charger(); },
      error: (e) => this.toast.fail(e),
    });
  }
}
