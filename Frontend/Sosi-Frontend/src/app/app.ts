import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './auth.service';
import { SERVICES } from './services';
import { ToastService } from './toast.service';

@Component({
  selector: 'app-root',
  imports: [FormsModule, RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
})
export class App {
  protected readonly auth = inject(AuthService);
  protected readonly toast = inject(ToastService);
  private readonly router = inject(Router);
  protected readonly services = SERVICES;

  protected username = '';
  protected password = '';
  protected readonly loginError = signal<string | null>(null);
  protected readonly busy = signal(false);

  protected login(): void {
    this.loginError.set(null);
    this.busy.set(true);
    this.auth.login(this.username.trim(), this.password).subscribe({
      next: () => { this.busy.set(false); this.password = ''; },
      error: (err: HttpErrorResponse) => {
        this.busy.set(false);
        this.loginError.set(err.status === 401 || err.status === 400 ? 'Utilisateur ou mot de passe incorrect.' : 'Keycloak est inaccessible (code ' + err.status + ').');
      },
    });
  }

  protected logout(): void { this.auth.logout(); void this.router.navigateByUrl('/'); }
}
