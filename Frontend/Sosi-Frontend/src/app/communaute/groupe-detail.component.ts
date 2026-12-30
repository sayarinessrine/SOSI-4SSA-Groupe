import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { AuthService } from '../auth.service';
import { ToastService } from '../toast.service';
import { Commentaire, Groupe, Membre, Publication, REACTIONS, TypeReaction, dateLisible, libelleTheme } from './communaute.models';
import { CommunauteService } from './communaute.service';

/** Un groupe ouvert : membres, publications, commentaires, réactions et signalement. */
@Component({
  selector: 'app-groupe-detail',
  imports: [FormsModule],
  template: `
    <button class="btn ghost small" (click)="retour.emit()">← Tous les groupes</button>

    @if (groupe(); as g) {
      <div class="head"><h2>{{ g.nom }}</h2><span class="badge">{{ theme(g.theme) }}</span></div>
      @if (g.statut === 'ARCHIVE') { <p class="notice">Ce groupe est archivé : il est en lecture seule.</p> }

      <section class="card">
        <h3>Membres ({{ membres().length }})</h3>
        <div class="actions">
          @for (m of membres(); track m.utilisateurId) {
            <span class="badge" [class.ok]="m.role === 'ADMIN'">{{ m.utilisateurId }}{{ m.role === 'ADMIN' ? ' (admin du groupe)' : '' }}
              @if (administre() && m.utilisateurId !== g.createurId && m.utilisateurId !== auth.username()) {
                <button class="lien" (click)="exclure(m)" [attr.aria-label]="'Exclure ' + m.utilisateurId">✕</button>
              }
            </span>
          }
        </div>
      </section>

      @if (g.monRole && g.statut === 'ACTIF') {
        <form class="card form" (ngSubmit)="publier()">
          <h3>{{ enModification() ? 'Modifier ma publication' : 'Écrire au groupe' }}</h3>
          <label>Titre <input name="titre" [(ngModel)]="titre" maxlength="120" /></label>
          <label>Message <textarea name="contenu" rows="3" maxlength="2000" [(ngModel)]="contenu"></textarea></label>
          <div class="actions">
            <button class="btn primary" type="submit" [disabled]="!titre.trim() || !contenu.trim()">{{ enModification() ? 'Enregistrer' : 'Publier' }}</button>
            @if (enModification()) { <button class="btn ghost" type="button" (click)="vider()">Annuler</button> }
          </div>
        </form>
      }

      @if (pret() && publications().length === 0) { <p class="empty">Aucune publication. Écrivez la première !</p> }
      <div class="list">
        @for (p of publications(); track p.id) {
          <article class="card item">
            <div class="between"><h3>{{ p.titre }}</h3>
              @if (p.statut === 'MASQUEE') { <span class="badge ko">Masquée par la modération</span> }</div>
            <p class="hint">{{ p.auteurId }} · {{ date(p.datePublication) }}{{ p.dateModification ? ' · modifiée' : '' }}</p>
            <p class="texte">{{ p.contenu }}</p>

            <div class="actions">
              @for (r of reactions; track r.type) {
                <button class="btn small" [class.primary]="p.maReaction === r.type" [class.ghost]="p.maReaction !== r.type"
                        [disabled]="!participe()" (click)="reagir(p, r.type)">{{ r.icone }} {{ r.label }} {{ p.reactions[r.type] ?? '' }}</button>
              }
              <button class="btn ghost small" (click)="basculerCommentaires(p)">💬 Commentaires ({{ p.nombreCommentaires }})</button>
            </div>
            <div class="actions">
              @if (p.auteurId === auth.username()) { @if (participe()) { <button class="btn ghost small" (click)="editer(p)">Modifier</button> } }
              @else { <button class="btn ghost small" (click)="signalement.set(signalement() === p.id ? null : p.id)">Signaler</button> }
              @if (p.auteurId === auth.username() || administre()) { <button class="btn danger small" (click)="supprimer(p)">Supprimer</button> }
            </div>

            @if (signalement() === p.id) {
              <form class="panel form" (ngSubmit)="signaler(p)">
                <label>Pourquoi signaler cette publication ?
                  <input name="motif" [(ngModel)]="motif" maxlength="300" placeholder="Propos blessants, publicité…" /></label>
                <div class="actions"><button class="btn primary small" type="submit" [disabled]="!motif.trim()">Envoyer le signalement</button></div>
              </form>
            }

            @if (ouverte() === p.id) {
              <div class="panel">
                @for (c of commentaires(); track c.id) {
                  <p><b>{{ c.auteurId }}</b><span class="hint"> · {{ date(c.dateCommentaire) }}</span>
                    @if (c.auteurId === auth.username() || administre()) {
                      <button class="lien" (click)="supprimerCommentaire(p, c)" aria-label="Supprimer le commentaire">✕</button>
                    }<br />{{ c.contenu }}</p>
                } @empty { <p class="hint">Aucun commentaire.</p> }
                @if (participe()) {
                  <form class="form" (ngSubmit)="commenter(p)">
                    <label>Votre commentaire <input name="commentaire" [(ngModel)]="commentaire" maxlength="1000" /></label>
                    <div class="actions"><button class="btn primary small" type="submit" [disabled]="!commentaire.trim()">Commenter</button></div>
                  </form>
                }
              </div>
            }
          </article>
        }
      </div>
    }
  `,
})
export class GroupeDetailComponent implements OnInit {
  readonly groupeId = input.required<string>();
  readonly retour = output<void>();

  protected readonly auth = inject(AuthService);
  private readonly api = inject(CommunauteService);
  private readonly toast = inject(ToastService);

  protected readonly theme = libelleTheme;
  protected readonly date = dateLisible;
  protected readonly reactions = REACTIONS;

  protected readonly groupe = signal<Groupe | null>(null);
  protected readonly membres = signal<Membre[]>([]);
  protected readonly publications = signal<Publication[]>([]);
  protected readonly commentaires = signal<Commentaire[]>([]);
  protected readonly pret = signal(false);
  protected readonly ouverte = signal<string | null>(null);      // publication dont on lit les commentaires
  protected readonly signalement = signal<string | null>(null);  // publication en cours de signalement
  protected readonly enModification = signal<string | null>(null);

  protected readonly administre = computed(() => this.auth.isAdmin() || this.groupe()?.monRole === 'ADMIN');
  protected readonly participe = computed(() => !!this.groupe()?.monRole && this.groupe()?.statut === 'ACTIF');

  protected titre = '';
  protected contenu = '';
  protected commentaire = '';
  protected motif = '';

  ngOnInit(): void { this.charger(); }

  private charger(): void {
    const id = this.groupeId();
    this.api.groupe(id).subscribe({ next: (g) => this.groupe.set(g), error: (e) => this.toast.fail(e) });
    this.api.membres(id).subscribe({ next: (m) => this.membres.set(m), error: (e) => this.toast.fail(e) });
    this.api.publications(id).subscribe({
      next: (p) => { this.publications.set(p); this.pret.set(true); },
      error: (e) => this.toast.fail(e),
    });
  }

  // ---- Publications ----
  protected publier(): void {
    const id = this.enModification();
    this.executer(id ? this.api.modifierPublication(id, this.titre, this.contenu) : this.api.publier(this.groupeId(), this.titre, this.contenu),
      id ? 'Publication modifiée.' : 'Publication envoyée.', () => this.vider());
  }
  protected editer(p: Publication): void {
    this.enModification.set(p.id);
    this.titre = p.titre;
    this.contenu = p.contenu;
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
  protected vider(): void { this.enModification.set(null); this.titre = ''; this.contenu = ''; }
  protected supprimer(p: Publication): void {
    if (confirm(`Supprimer « ${p.titre} » ?`)) this.executer(this.api.supprimerPublication(p.id), 'Publication supprimée.');
  }

  // ---- Commentaires ----
  protected basculerCommentaires(p: Publication): void {
    if (this.ouverte() === p.id) { this.ouverte.set(null); return; }
    this.commentaires.set([]);
    this.ouverte.set(p.id);
    this.lireCommentaires(p.id);
  }
  protected commenter(p: Publication): void {
    this.executer(this.api.commenter(p.id, this.commentaire), 'Commentaire ajouté.', () => { this.commentaire = ''; this.lireCommentaires(p.id); });
  }
  protected supprimerCommentaire(p: Publication, c: Commentaire): void {
    this.executer(this.api.supprimerCommentaire(p.id, c.id), 'Commentaire supprimé.', () => this.lireCommentaires(p.id));
  }
  private lireCommentaires(id: string): void {
    this.api.commentaires(id).subscribe({ next: (c) => this.commentaires.set(c), error: (e) => this.toast.fail(e) });
  }

  // ---- Réactions, signalement, membres ----
  protected reagir(p: Publication, type: TypeReaction): void {
    this.executer(p.maReaction === type ? this.api.retirerReaction(p.id) : this.api.reagir(p.id, type));
  }
  protected signaler(p: Publication): void {
    this.executer(this.api.signaler(p.id, this.motif), 'Merci. Un administrateur va examiner cette publication.', () => { this.motif = ''; this.signalement.set(null); });
  }
  protected exclure(m: Membre): void {
    if (confirm(`Exclure ${m.utilisateurId} du groupe ?`)) this.executer(this.api.retirer(this.groupeId(), m.utilisateurId), 'Membre exclu.');
  }

  /** Exécute une action, affiche le résultat, puis recharge le groupe. */
  private executer(action: Observable<unknown>, succes?: string, apres?: () => void): void {
    action.subscribe({
      next: () => { if (succes) this.toast.ok(succes); apres?.(); this.charger(); },
      error: (e) => this.toast.fail(e),
    });
  }
}
