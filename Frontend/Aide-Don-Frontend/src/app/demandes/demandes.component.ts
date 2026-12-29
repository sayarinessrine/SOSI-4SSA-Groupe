import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api.service';
import { AuthService } from '../auth.service';
import { ConfirmerComponent } from '../confirmer.component';
import { Centre, Demande, DemandeRequest, GROUPES, NIVEAUX, STATUTS, StatutDemande } from '../models';
import { ToastService } from '../toast.service';
import { DonneurComponent } from './donneur.component';

@Component({
  selector: 'app-demandes',
  imports: [FormsModule, DatePipe, ConfirmerComponent, DonneurComponent],
  templateUrl: './demandes.component.html',
})
export class DemandesComponent {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  private readonly auth = inject(AuthService);
  protected readonly groupes = GROUPES;
  protected readonly niveaux = NIVEAUX;
  protected readonly statuts = STATUTS;

  protected readonly demandes = signal<Demande[]>([]);
  protected readonly centres = signal<Centre[]>([]);
  private readonly miennes = signal<Set<number>>(new Set());
  /** null = formulaire fermé, 0 = nouvelle demande, sinon numéro de la demande modifiée. */
  protected readonly edition = signal<number | null>(null);
  protected readonly titre = computed(() => this.edition() ? `Modifier la demande n°${this.edition()}` : 'Nouvelle demande');
  protected statut: StatutDemande | '' = 'OUVERTE';
  protected region = '';
  protected form: DemandeRequest = this.vide();

  constructor() {
    this.charger();
    this.api.centres().subscribe({ next: (c) => this.centres.set(c), error: (e) => this.toast.fail(e) });
  }

  protected charger(): void {
    const error = (e: unknown) => this.toast.fail(e);
    this.api.demandes(this.statut, this.region).subscribe({ next: (d) => this.demandes.set(d), error });
    this.api.mesDemandes().subscribe({ next: (d) => this.miennes.set(new Set(d.map((x) => x.idDemande))), error });
  }

  protected peutModifier(d: Demande): boolean { return this.auth.isAdmin() || this.miennes().has(d.idDemande); }
  protected estMienne(d: Demande): boolean { return this.miennes().has(d.idDemande); }
  protected groupe(d: Demande): string { return GROUPES.find((g) => g.id === d.groupeSanguin)?.label ?? ''; }
  protected niveau(d: Demande): string { return NIVEAUX.find((n) => n.id === d.urgence)!.label; }

  protected nouvelle(): void { this.form = this.vide(); this.edition.set(0); }

  protected modifier(d: Demande): void {
    const { typeDemande, region, typeOrgane, groupeSanguin, urgence, idCentre } = d;
    this.form = { typeDemande, region, typeOrgane, groupeSanguin, urgence, idCentre };
    this.edition.set(d.idDemande);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  protected enregistrer(): void {
    const id = this.edition();
    const corps = { ...this.form, typeOrgane: this.form.typeDemande === 'ORGANE' ? this.form.typeOrgane : null };
    (id ? this.api.modifierDemande(id, corps) : this.api.creerDemande(corps)).subscribe({
      next: () => { this.edition.set(null); this.toast.ok(id ? 'Demande modifiée' : 'Demande publiée'); this.charger(); },
      error: (e) => this.toast.fail(e),
    });
  }

  protected satisfaite(d: Demande): void {
    this.api.statutDemande(d.idDemande, 'SATISFAITE').subscribe({
      next: () => { this.toast.ok('Demande satisfaite'); this.charger(); }, error: (e) => this.toast.fail(e),
    });
  }

  protected supprimer(d: Demande): void {
    this.api.supprimerDemande(d.idDemande).subscribe({
      next: () => { this.toast.ok('Demande supprimée'); this.charger(); }, error: (e) => this.toast.fail(e),
    });
  }

  private vide(): DemandeRequest {
    return { typeDemande: 'SANG', region: '', typeOrgane: null, groupeSanguin: null, urgence: 'MOYEN', idCentre: null };
  }
}
