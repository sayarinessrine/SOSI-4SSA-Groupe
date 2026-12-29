import { Component, input, output, signal } from '@angular/core';

/** Bouton en deux temps : évite de supprimer quelque chose par erreur. */
@Component({
  selector: 'app-confirmer',
  template: `
    @if (demande()) {
      <button type="button" class="btn small danger" (click)="demande.set(false); confirme.emit()">Confirmer</button>
      <button type="button" class="btn small ghost" (click)="demande.set(false)">Non</button>
    } @else {
      <button type="button" class="btn small danger" (click)="demande.set(true)">{{ texte() }}</button>
    }
  `,
  styles: ':host { display: inline-flex; gap: 8px; }',
})
export class ConfirmerComponent {
  readonly texte = input('Supprimer');
  readonly confirme = output<void>();
  protected readonly demande = signal(false);
}
