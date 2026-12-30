import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { AuthService } from '../auth.service';
import { ToastService } from '../toast.service';
import { Groupe, GroupeForm, Recommandation, Regles, THEMES, Theme, libelleTheme } from './communaute.models';
import { CommunauteService } from './communaute.service';
import { GroupeDetailComponent } from './groupe-detail.component';
import { ModerationComponent } from './moderation.component';

type Onglet = 'groupes' | 'conseils' | 'moderation';

/** Page Communauté : groupes de soutien (CRUD), groupes conseillés (OpenFeign vers Bien-être) et modération (admin). */
@Component({
  selector: 'app-communaute',
  imports: [FormsModule, GroupeDetailComponent, ModerationComponent],
  template: `
    <section class="card intro">
      <h2>👥 Communauté</h2>
      @if (regles(); as r) { <p>{{ r.messageBienvenue }}</p> }
      <p class="hint">Service Eureka : <code>COMMUNITY-SERVICE</code> · message et règles fournis par le Config Server · conseils personnalisés avec OpenFeign vers WELLNESS-SERVICE</p>
    </section>

    @if (ouvert(); as id) {
      <app-groupe-detail [groupeId]="id" (retour)="fermer()" />
    } @else {
      <div class="subtabs">
        <button [class.active]="onglet() === 'groupes'" (click)="choisir('groupes')">Groupes</button>
        <button [class.active]="onglet() === 'conseils'" (click)="choisir('conseils')">Conseillés pour moi</button>
        @if (auth.isAdmin()) {
          <button [class.active]="onglet() === 'moderation'" (click)="choisir('moderation')">Modération</button>
        }
      </div>

      @if (onglet() === 'moderation') { <app-moderation /> }

      @if (onglet() === 'conseils' && conseil(); as c) {
        <p class="notice">{{ c.motif }}</p>
        @if (c.groupes.length === 0) { <p class="empty">Aucun nouveau groupe à vous proposer pour le moment.</p> }
      }

      @if (onglet() === 'groupes') {
        <div class="head">
          <label class="inline">Thème
            <select name="filtre" [ngModel]="filtre()" (ngModelChange)="filtrer($event)">
              <option [ngValue]="null">Tous</option>
              @for (t of themes; track t.valeur) { <option [ngValue]="t.valeur">{{ t.label }}</option> }
            </select></label>
          @if (!formulaire()) { <button class="btn primary small" (click)="nouveau()">Créer un groupe</button> }
        </div>
        @if (formulaire(); as f) {
          <form class="card form" (ngSubmit)="enregistrer(f)">
            <h3>{{ enModification() ? 'Modifier le groupe' : 'Nouveau groupe' }}</h3>
            <div class="row">
              <label>Nom <input name="nom" [(ngModel)]="f.nom" maxlength="80" placeholder="Gérer le stress des examens" /></label>
              <label>Thème
                <select name="theme" [(ngModel)]="f.theme">
                  @for (t of themes; track t.valeur) { <option [ngValue]="t.valeur">{{ t.label }}</option> }
                </select></label>
            </div>
            <label>Description <textarea name="description" rows="2" maxlength="500" [(ngModel)]="f.description"></textarea></label>
            <div class="actions">
              <button class="btn primary" type="submit" [disabled]="!f.nom.trim()">{{ enModification() ? 'Enregistrer' : 'Créer le groupe' }}</button>
              <button class="btn ghost" type="button" (click)="formulaire.set(null)">Annuler</button>
            </div>
          </form>
        }
        @if (pret() && groupes().length === 0) { <p class="empty">Aucun groupe pour ce thème. Créez le premier !</p> }
      }

      @if (onglet() !== 'moderation') {
        <div class="grid">
          @for (g of affiches(); track g.id) {
            <article class="card item">
              <div class="between">
                <h3>{{ g.nom }}</h3>
                @if (g.statut === 'ARCHIVE') { <span class="badge ko">Archivé</span> }
                @else if (g.monRole) { <span class="badge ok">{{ g.monRole === 'ADMIN' ? 'Mon groupe' : 'Membre' }}</span> }
              </div>
              <p class="hint">{{ theme(g.theme) }} · {{ g.nombreMembres }} {{ g.nombreMembres > 1 ? 'membres' : 'membre' }} · créé par {{ g.createurId }}</p>
              @if (g.description) { <p>{{ g.description }}</p> }
              <div class="actions">
                @if (g.monRole || auth.isAdmin()) { <button class="btn primary small" (click)="ouvert.set(g.id)">Ouvrir</button> }
                @if (!g.monRole && g.statut === 'ACTIF') { <button class="btn ghost small" (click)="rejoindre(g)">Rejoindre</button> }
                @if (g.monRole === 'MEMBRE') { <button class="btn ghost small" (click)="quitter(g)">Quitter</button> }
                @if (g.monRole === 'ADMIN' || auth.isAdmin()) {
                  <button class="btn ghost small" (click)="editer(g)">Modifier</button>
                  <button class="btn ghost small" (click)="archiver(g)">{{ g.statut === 'ACTIF' ? 'Archiver' : 'Réactiver' }}</button>
                  <button class="btn danger small" (click)="supprimer(g)">Supprimer</button>
                }
              </div>
            </article>
          }
        </div>
      }
    }
  `,
})
export class CommunauteComponent {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(CommunauteService);
  private readonly toast = inject(ToastService);

  protected readonly themes = THEMES;
  protected readonly theme = libelleTheme;
  protected readonly onglet = signal<Onglet>('groupes');
  protected readonly ouvert = signal<string | null>(null);
  protected readonly regles = signal<Regles | null>(null);
  protected readonly groupes = signal<Groupe[]>([]);
  protected readonly conseil = signal<Recommandation | null>(null);
  protected readonly filtre = signal<Theme | null>(null);
  protected readonly pret = signal(false);
  protected readonly formulaire = signal<GroupeForm | null>(null);
  protected readonly enModification = signal<string | null>(null);

  constructor() {
    this.api.regles().subscribe({ next: (r) => this.regles.set(r), error: () => this.regles.set(null) });
    this.charger();
  }

  protected affiches(): Groupe[] { return this.onglet() === 'conseils' ? (this.conseil()?.groupes ?? []) : this.groupes(); }

  protected choisir(o: Onglet): void { this.onglet.set(o); this.formulaire.set(null); this.charger(); }
  protected filtrer(t: Theme | null): void { this.filtre.set(t); this.charger(); }
  protected fermer(): void { this.ouvert.set(null); this.charger(); }

  private charger(): void {
    if (this.onglet() === 'groupes') {
      this.api.lister(this.filtre()).subscribe({
        next: (g) => { this.groupes.set(g); this.pret.set(true); },
        error: (e) => this.toast.fail(e),
      });
    } else if (this.onglet() === 'conseils') {
      this.api.recommandes().subscribe({ next: (c) => this.conseil.set(c), error: (e) => this.toast.fail(e) });
    }
  }

  protected nouveau(): void {
    this.enModification.set(null);
    this.formulaire.set({ nom: '', description: '', theme: 'STRESS_ANXIETE' });
  }
  protected editer(g: Groupe): void {
    this.onglet.set('groupes');
    this.enModification.set(g.id);
    this.formulaire.set({ nom: g.nom, description: g.description ?? '', theme: g.theme });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
  protected enregistrer(f: GroupeForm): void {
    const id = this.enModification();
    this.executer(id ? this.api.modifier(id, f) : this.api.creer(f), id ? 'Groupe modifié.' : 'Groupe créé.', () => this.formulaire.set(null));
  }

  protected rejoindre(g: Groupe): void { this.executer(this.api.rejoindre(g.id), `Bienvenue dans « ${g.nom} ».`); }
  protected quitter(g: Groupe): void {
    if (confirm(`Quitter « ${g.nom} » ?`)) this.executer(this.api.retirer(g.id, this.auth.username()!), 'Vous avez quitté le groupe.');
  }
  protected archiver(g: Groupe): void {
    const archive = g.statut === 'ACTIF';
    this.executer(this.api.changerStatut(g.id, archive ? 'ARCHIVE' : 'ACTIF'), archive ? 'Groupe archivé : il est en lecture seule.' : 'Groupe réactivé.');
  }
  protected supprimer(g: Groupe): void {
    if (confirm(`Supprimer « ${g.nom} » et toutes ses publications ?`)) this.executer(this.api.supprimer(g.id), 'Groupe supprimé.');
  }

  /** Exécute une action, affiche le résultat, puis recharge la liste. */
  private executer(action: Observable<unknown>, succes: string, apres?: () => void): void {
    action.subscribe({
      next: () => { this.toast.ok(succes); apres?.(); this.charger(); },
      error: (e) => this.toast.fail(e),
    });
  }
}
