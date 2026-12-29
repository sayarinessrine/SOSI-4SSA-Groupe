import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { environment } from '../environments/environment';
import { AuthService } from './auth.service';
import { CentresComponent } from './centres/centres.component';
import { DemandesComponent } from './demandes/demandes.component';
import { NotificationsComponent } from './notifications/notifications.component';
import { SosComponent } from './sos/sos.component';
import { ToastService } from './toast.service';

type Page = 'sos' | 'demandes' | 'centres' | 'notifications';

@Component({
  selector: 'app-root',
  imports: [FormsModule, SosComponent, DemandesComponent, CentresComponent, NotificationsComponent],
  templateUrl: './app.html',
})
export class App {
  protected readonly auth = inject(AuthService);
  protected readonly toast = inject(ToastService);
  protected readonly demo = environment.demo;
  protected readonly page = signal<Page>('sos');
  protected readonly pages: { id: Page; label: string; icon: string }[] = [
    { id: 'sos', label: 'SOS', icon: '🆘' },
    { id: 'demandes', label: 'Dons', icon: '🩸' },
    { id: 'centres', label: 'Centres', icon: '🏥' },
    { id: 'notifications', label: 'Notifications', icon: '🔔' },
  ];

  protected username = '';
  protected password = '';
  protected readonly erreur = signal<string | null>(null);
  protected readonly occupe = signal(false);

  protected login(): void {
    this.erreur.set(null);
    this.occupe.set(true);
    this.auth.login(this.username.trim(), this.password).subscribe({
      next: () => { this.occupe.set(false); this.password = ''; this.page.set('sos'); },
      error: (e: HttpErrorResponse) => {
        this.occupe.set(false);
        this.erreur.set(e.status === 400 || e.status === 401
          ? 'Utilisateur ou mot de passe incorrect.' : `Keycloak ne répond pas (code ${e.status}).`);
      },
    });
  }

  protected entrer(nom: string, role: 'user' | 'admin'): void { this.auth.loginDemo(nom, role); this.page.set('sos'); }
}
