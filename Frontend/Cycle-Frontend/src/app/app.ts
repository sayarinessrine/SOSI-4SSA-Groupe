import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from './auth.service';
import { CentresComponent } from './centres/centres.component';
import { CyclesComponent } from './cycles/cycles.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { SymptomesComponent } from './symptomes/symptomes.component';
import { ToastService } from './toast.service';

type View = 'accueil' | 'cycles' | 'symptomes' | 'centres';

@Component({
  selector: 'app-root',
  imports: [FormsModule, DashboardComponent, CyclesComponent, SymptomesComponent, CentresComponent],
  templateUrl: './app.html',
})
export class App {
  protected readonly auth = inject(AuthService);
  protected readonly toast = inject(ToastService);

  protected readonly view = signal<View>('accueil');
  protected readonly tabs: { id: View; label: string; icon: string }[] = [
    { id: 'accueil', label: 'Accueil', icon: '🏠' },
    { id: 'cycles', label: 'Cycles', icon: '📅' },
    { id: 'symptomes', label: 'Symptômes', icon: '🩺' },
    { id: 'centres', label: "Centres d'aide", icon: '🤝' },
  ];

  protected username = '';
  protected password = '';
  protected readonly loginError = signal<string | null>(null);
  protected readonly busy = signal(false);

  protected login(): void {
    this.loginError.set(null);
    this.busy.set(true);
    this.auth.login(this.username.trim(), this.password).subscribe({
      next: () => { this.busy.set(false); this.password = ''; this.view.set('accueil'); },
      error: (err: HttpErrorResponse) => {
        this.busy.set(false);
        this.loginError.set(err.status === 401 || err.status === 400 ? 'Utilisateur ou mot de passe incorrect.' : 'Keycloak est inaccessible (code ' + err.status + ').');
      },
    });
  }

  protected logout(): void { this.auth.logout(); this.view.set('accueil'); }
}
