import { HttpErrorResponse } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';

export interface Toast { text: string; kind: 'ok' | 'ko'; }

/** Petits messages affiches en bas de l'ecran (succes / erreur). */
@Injectable({ providedIn: 'root' })
export class ToastService {
  readonly toast = signal<Toast | null>(null);
  private timer: ReturnType<typeof setTimeout> | undefined;

  ok(text: string): void { this.show({ text, kind: 'ok' }); }

  fail(err: unknown): void {
    this.show({ text: this.explain(err), kind: 'ko' });
  }

  private show(t: Toast): void {
    this.toast.set(t);
    clearTimeout(this.timer);
    this.timer = setTimeout(() => this.toast.set(null), 4500);
  }

  private explain(err: unknown): string {
    if (!(err instanceof HttpErrorResponse)) return 'Erreur inattendue.';
    const detail = (err.error && (err.error.message || err.error.detail)) as string | undefined;
    switch (err.status) {
      case 0: return 'Gateway inaccessible.';
      case 400: return detail ? 'Données invalides : ' + detail : 'Données invalides (vérifiez le formulaire).';
      case 401: return 'Session expirée : reconnectez-vous.';
      case 403: return detail ?? "Action refusée : réservée à l'administrateur (rôle admin).";
      case 404: return detail ?? 'Élément introuvable.';
      case 409: case 422: return detail ?? 'Action impossible.';
      case 503: return 'Service indisponible (non enregistré dans Eureka ?).';
      default: return 'Erreur ' + err.status + (detail ? ' : ' + detail : '.');
    }
  }
}
