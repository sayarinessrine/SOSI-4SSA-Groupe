import { HttpErrorResponse } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';

/** Petits messages en bas de l'écran. Les erreurs viennent du JSON "Problem Details" du service. */
@Injectable({ providedIn: 'root' })
export class ToastService {
  readonly toast = signal<{ text: string; ko: boolean } | null>(null);
  private timer: ReturnType<typeof setTimeout> | undefined;

  ok(text: string): void { this.show(text, false); }
  fail(err: unknown): void { this.show(this.expliquer(err), true); }

  private show(text: string, ko: boolean): void {
    this.toast.set({ text, ko });
    clearTimeout(this.timer);
    this.timer = setTimeout(() => this.toast.set(null), 5000);
  }

  private expliquer(err: unknown): string {
    if (!(err instanceof HttpErrorResponse)) return 'Erreur inattendue.';
    const champs = err.error?.erreurs as Record<string, string> | undefined;
    if (champs) return Object.entries(champs).map(([champ, message]) => `${champ} : ${message}`).join(', ');
    if (err.status === 401) return 'Session expirée : reconnectez-vous.';
    if (err.error?.detail) return err.error.detail;
    if (err.status === 403) return "Action refusée : vous n'avez pas le rôle nécessaire.";
    if (err.status === 0 || err.status >= 500) return 'Le service Aide & Don ne répond pas. Réessayez dans un instant.';
    return `Erreur ${err.status}.`;
  }
}
