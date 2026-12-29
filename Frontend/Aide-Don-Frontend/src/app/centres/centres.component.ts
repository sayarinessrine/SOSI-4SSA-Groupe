import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api.service';
import { AuthService } from '../auth.service';
import { ConfirmerComponent } from '../confirmer.component';
import { Centre, CentreRequest } from '../models';
import { maPosition } from '../position';
import { ToastService } from '../toast.service';

@Component({
  selector: 'app-centres',
  imports: [FormsModule, DecimalPipe, ConfirmerComponent],
  template: `
    <div class="head">
      <h2>Centres de don</h2>
      @if (auth.isAdmin() && !ajout()) { <button class="btn small primary" (click)="ajout.set(true)">Ajouter un centre</button> }
    </div>

    @if (ajout()) {
      <form #f="ngForm" class="card form" (ngSubmit)="creer()">
        <div class="row">
          <label>Nom <input name="nom" [(ngModel)]="form.nom" required maxlength="150" /></label>
          <label>Région <input name="reg" [(ngModel)]="form.region" required maxlength="100" /></label>
          <label>Adresse <input name="adr" [(ngModel)]="form.adresse" maxlength="255" /></label>
          <label>Téléphone <input name="tel" type="tel" [(ngModel)]="form.telephone" maxlength="20" /></label>
          <label>Horaire <input name="hor" [(ngModel)]="form.horaire" maxlength="100" placeholder="ex. Lun-Sam 08:00-14:00" /></label>
          <label>Latitude <input name="lat" type="number" step="any" min="-90" max="90" [(ngModel)]="form.latitude" /></label>
          <label>Longitude <input name="lon" type="number" step="any" min="-180" max="180" [(ngModel)]="form.longitude" /></label>
        </div>
        <div class="actions">
          <button class="btn primary" type="submit" [disabled]="f.invalid">Enregistrer</button>
          <button class="btn ghost" type="button" (click)="ajout.set(false)">Fermer</button>
        </div>
      </form>
    }

    <form class="card form" (ngSubmit)="chercher()">
      <div class="row">
        <label>Région <input name="r" [(ngModel)]="region" placeholder="toutes" /></label>
        <label>Rayon autour de moi : {{ rayon }} km <input name="k" type="range" min="5" max="300" step="5" [(ngModel)]="rayon" /></label>
      </div>
      <div class="actions">
        <button class="btn small ghost" type="submit">Rechercher</button>
        <button class="btn small primary" type="button" (click)="proches()" [disabled]="recherche()">{{ recherche() ? 'Localisation…' : 'Près de moi' }}</button>
      </div>
    </form>
    @if (info()) { <p class="notice">{{ info() }}</p> }

    <div class="grid">
      @for (c of centres(); track c.idCentre) {
        <article class="card">
          <div class="between"><h3>{{ c.nom }}</h3>@if (c.distanceKm !== null) { <span class="badge ok">{{ c.distanceKm | number: '1.0-1' }} km</span> }</div>
          <p>{{ c.adresse || c.region }}</p>
          <p class="hint">{{ c.horaire }}</p>
          @if (c.telephone) { <a [href]="'tel:' + c.telephone">{{ c.telephone }}</a> }
          <div class="actions">
            @if (c.latitude !== null) { <a [href]="'https://www.google.com/maps?q=' + c.latitude + ',' + c.longitude" target="_blank" rel="noopener">Voir sur la carte</a> }
            @if (auth.isAdmin()) { <app-confirmer (confirme)="supprimer(c)" /> }
          </div>
        </article>
      } @empty { <p class="empty">Aucun centre trouvé.</p> }
    </div>
  `,
})
export class CentresComponent {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);
  protected readonly centres = signal<Centre[]>([]);
  protected readonly ajout = signal(false);
  protected readonly recherche = signal(false);
  protected readonly info = signal('');
  protected region = '';
  protected rayon = 30;
  protected form: CentreRequest = this.vide();

  constructor() { this.chercher(); }

  protected chercher(): void {
    this.info.set('');
    this.api.centres(this.region).subscribe({ next: (c) => this.centres.set(c), error: (e) => this.toast.fail(e) });
  }

  protected async proches(): Promise<void> {
    this.recherche.set(true);
    const position = await maPosition();
    this.recherche.set(false);
    this.info.set(position ? '' : 'Position indisponible : distances calculées depuis le centre de Tunis.');
    this.api.centresProches(position ?? { latitude: 36.8065, longitude: 10.1815 }, this.rayon)
      .subscribe({ next: (c) => this.centres.set(c), error: (e) => this.toast.fail(e) });
  }

  protected creer(): void {
    this.api.creerCentre(this.form).subscribe({
      next: () => { this.form = this.vide(); this.ajout.set(false); this.toast.ok('Centre ajouté'); this.chercher(); },
      error: (e) => this.toast.fail(e),
    });
  }

  protected supprimer(c: Centre): void {
    this.api.supprimerCentre(c.idCentre).subscribe({
      next: () => { this.toast.ok('Centre supprimé'); this.chercher(); }, error: (e) => this.toast.fail(e),
    });
  }

  private vide(): CentreRequest {
    return { nom: '', adresse: null, region: '', telephone: null, horaire: null, latitude: null, longitude: null };
  }
}
