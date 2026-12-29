import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { environment } from '../../environments/environment';
import { ApiService } from '../api.service';
import { ConfirmerComponent } from '../confirmer.component';
import { Notification } from '../models';
import { ToastService } from '../toast.service';

/** Notifications créées en arrière-plan par le service, à partir des messages RabbitMQ. */
@Component({
  selector: 'app-notifications',
  imports: [DatePipe, ConfirmerComponent],
  template: `
    <div class="head"><h2>Notifications</h2><button class="btn small ghost" (click)="charger()">Actualiser</button></div>
    <div class="list">
      @for (n of notifications(); track n.idNotification) {
        <article class="card" [class.new]="!n.lue">
          <h3>{{ n.titre }}</h3>
          <p>{{ n.message }}</p>
          <p class="hint">{{ n.dateCreation | date: 'dd/MM/yyyy HH:mm' }}</p>
          <div class="actions">
            @if (!n.lue) { <button class="btn small ghost" (click)="lire(n)">Marquer comme lue</button> }
            <app-confirmer (confirme)="supprimer(n)" />
          </div>
        </article>
      } @empty {
        <p class="empty">{{ demo ? 'Vide en mode démo : les notifications arrivent par RabbitMQ.' : 'Aucune notification.' }}</p>
      }
    </div>
  `,
})
export class NotificationsComponent {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  protected readonly demo = environment.demo;
  protected readonly notifications = signal<Notification[]>([]);

  constructor() { this.charger(); }

  protected charger(): void {
    this.api.notifications().subscribe({ next: (n) => this.notifications.set(n), error: (e) => this.toast.fail(e) });
  }
  protected lire(n: Notification): void {
    this.api.marquerLue(n.idNotification).subscribe({ next: () => this.charger(), error: (e) => this.toast.fail(e) });
  }
  protected supprimer(n: Notification): void {
    this.api.supprimerNotification(n.idNotification).subscribe({ next: () => this.charger(), error: (e) => this.toast.fail(e) });
  }
}
