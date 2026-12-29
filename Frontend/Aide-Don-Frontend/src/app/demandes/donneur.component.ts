import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api.service';
import { ConfirmerComponent } from '../confirmer.component';
import { Donneur, DonneurRequest, GROUPES } from '../models';
import { ToastService } from '../toast.service';

/** Profil donneur : une personne inscrite est notifiée quand une demande compatible arrive dans sa région. */
@Component({
  selector: 'app-donneur',
  imports: [FormsModule, DatePipe, ConfirmerComponent],
  template: `
    <section>
      <div class="head">
        <h2>Je suis donneur</h2>
        @if (!profil() && !ouvert()) { <button class="btn small primary" (click)="ouvert.set(true)">M'inscrire</button> }
      </div>
      @if (profil(); as p) {
        <article class="card">
          <div class="between">
            <h3>{{ p.prenom }} {{ p.nom }} ({{ p.groupeSanguinLabel }})</h3>
            <span class="badge" [class.ok]="p.eligibleDonSang" [class.warn]="!p.eligibleDonSang">{{ p.eligibleDonSang ? 'Peut donner' : 'En attente' }}</span>
          </div>
          <p>{{ p.region }}</p>
          @if (!p.eligibleDonSang) { <p class="hint">Prochain don possible le {{ p.prochainDonPossible | date: 'dd/MM/yyyy' }}.</p> }
          <div class="actions">
            @if (p.eligibleDonSang) { <button class="btn small primary" (click)="don()">J'ai donné aujourd'hui</button> }
            <app-confirmer texte="Me désinscrire" (confirme)="quitter()" />
          </div>
        </article>
      } @else if (ouvert()) {
        <form #f="ngForm" class="card form" (ngSubmit)="inscrire()">
          <div class="row">
            <label>Nom <input name="nom" [(ngModel)]="form.nom" required maxlength="100" /></label>
            <label>Prénom <input name="prenom" [(ngModel)]="form.prenom" required maxlength="100" /></label>
            <label>Âge (18 à 65) <input name="age" type="number" min="18" max="65" [(ngModel)]="form.age" required /></label>
            <label>Téléphone <input name="tel" type="tel" [(ngModel)]="form.telephone" required placeholder="+216 20 111 222" /></label>
            <label>Groupe sanguin
              <select name="g" [(ngModel)]="form.groupeSanguin">@for (g of groupes; track g.id) { <option [value]="g.id">{{ g.label }}</option> }</select></label>
            <label>Région <input name="region" [(ngModel)]="form.region" required maxlength="100" placeholder="ex. Tunis" /></label>
          </div>
          <div class="actions">
            <button class="btn primary" type="submit" [disabled]="f.invalid">M'inscrire</button>
            <button class="btn ghost" type="button" (click)="ouvert.set(false)">Fermer</button>
          </div>
        </form>
      } @else {
        <p class="hint">Inscrivez-vous pour être prévenu quand quelqu'un a besoin de votre groupe sanguin dans votre région.</p>
      }
    </section>
  `,
})
export class DonneurComponent {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  protected readonly groupes = GROUPES;
  protected readonly profil = signal<Donneur | null>(null);
  protected readonly ouvert = signal(false);
  protected form: DonneurRequest = {
    nom: '', prenom: '', age: null, telephone: '', groupeSanguin: 'O_POS', region: '', donneurOrgane: false, disponible: true, dateDernierDon: null,
  };

  constructor() {
    this.api.monProfil().subscribe({
      next: (p) => this.profil.set(p),
      error: (e: HttpErrorResponse) => { if (e.status !== 404) this.toast.fail(e); }, // 404 = pas encore inscrit
    });
  }

  protected inscrire(): void {
    this.api.inscrire(this.form).subscribe({
      next: (p) => { this.profil.set(p); this.ouvert.set(false); this.toast.ok('Merci, vous êtes inscrit comme donneur'); },
      error: (e) => this.toast.fail(e),
    });
  }

  protected don(): void {
    this.api.declarerDon().subscribe({ next: (p) => { this.profil.set(p); this.toast.ok('Merci pour votre don'); }, error: (e) => this.toast.fail(e) });
  }

  protected quitter(): void {
    this.api.desinscrire().subscribe({ next: () => { this.profil.set(null); this.toast.ok('Vous êtes désinscrit'); }, error: (e) => this.toast.fail(e) });
  }
}
