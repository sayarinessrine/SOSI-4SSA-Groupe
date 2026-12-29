import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api.service';
import { AuthService } from '../auth.service';
import { ConfirmerComponent } from '../confirmer.component';
import { Contact, STATUTS, StatutUrgence, Urgence } from '../models';
import { maPosition } from '../position';
import { ToastService } from '../toast.service';

@Component({
  selector: 'app-sos',
  imports: [FormsModule, DatePipe, ConfirmerComponent],
  templateUrl: './sos.component.html',
})
export class SosComponent {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);
  protected readonly statuts = STATUTS;

  protected readonly envoi = signal(false);
  protected readonly dernier = signal<Urgence | null>(null);
  protected readonly historique = signal<Urgence[]>([]);
  protected readonly actives = signal<Urgence[]>([]);
  protected readonly contacts = signal<Contact[]>([]);
  protected readonly ajout = signal(false);
  protected message = '';
  protected contact: Contact = this.contactVide();

  constructor() { this.charger(); }

  protected async lancer(): Promise<void> {
    this.envoi.set(true);
    const position = await maPosition();
    this.api.sos({ message: this.message.trim() || null, ...position }).subscribe({
      next: (u) => { this.envoi.set(false); this.message = ''; this.dernier.set(u); this.charger(); },
      error: (e) => { this.envoi.set(false); this.toast.fail(e); },
    });
  }

  protected changer(u: Urgence, statut: StatutUrgence): void {
    this.api.statutUrgence(u.idUrgence, statut).subscribe({
      next: () => {
        if (this.dernier()?.idUrgence === u.idUrgence) this.dernier.set(null);
        this.toast.ok(`SOS n°${u.idUrgence} : ${STATUTS[statut].toLowerCase()}`);
        this.charger();
      },
      error: (e) => this.toast.fail(e),
    });
  }

  protected ajouterContact(): void {
    const c = this.contact;
    this.api.creerContact({ ...c, lien: c.lien || null, email: c.email || null }).subscribe({
      next: () => { this.contact = this.contactVide(); this.ajout.set(false); this.toast.ok('Contact ajouté'); this.charger(); },
      error: (e) => this.toast.fail(e),
    });
  }

  protected supprimerContact(c: Contact): void {
    this.api.supprimerContact(c.idContact!).subscribe({
      next: () => { this.toast.ok('Contact supprimé'); this.charger(); },
      error: (e) => this.toast.fail(e),
    });
  }

  protected enCours(u: Urgence): boolean { return u.statut === 'EN_ATTENTE' || u.statut === 'EN_COURS'; }
  protected carte(u: Urgence): string { return `https://www.google.com/maps?q=${u.latitude},${u.longitude}`; }

  private charger(): void {
    const error = (e: unknown) => this.toast.fail(e);
    this.api.contacts().subscribe({ next: (c) => this.contacts.set(c), error });
    this.api.mesUrgences().subscribe({ next: (u) => this.historique.set(u), error });
    if (this.auth.isAdmin()) this.api.urgencesActives().subscribe({ next: (u) => this.actives.set(u), error });
  }

  private contactVide(): Contact { return { nom: '', lien: '', telephone: '', email: '' }; }
}
