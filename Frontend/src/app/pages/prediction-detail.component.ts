import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';
import { Prediction } from '../models';
import { WellnessApiService } from '../wellness-api.service';

@Component({
  selector: 'app-prediction-detail',
  imports: [CommonModule, RouterLink],
  template: `
    <div class="narrow-shell">
      <a class="back-link" routerLink="/historique">← Retour à l’historique</a>
      @if (error) {
        <div class="notice notice-error">{{ error }}</div>
      } @else if (loading) {
        <div class="panel loading">Chargement de l’analyse…</div>
      } @else if (prediction) {
        <p class="eyebrow">RÉSULTAT PERSONNEL</p>
        <h1>Votre analyse</h1>
        <p class="lede">Réalisée le {{ prediction.createdAt | date: 'dd/MM/yyyy à HH:mm' }}</p>
        <section class="panel detail-panel">
          <div class="result-row">
            <div class="score-ring">
              <span>{{ prediction.scoreStress | number: '1.0-0' }}</span
              ><small>/100</small>
            </div>
            <div class="result-copy">
              <span
                class="pill"
                [ngClass]="'pill-' + prediction.predictedStressType.toLowerCase()"
                >{{ prediction.predictedLabel }}</span
              >
              <p>
                Confiance de l’analyse : {{ prediction.confidenceScore * 100 | number: '1.0-0' }} %
              </p>
              <span class="muted">Modèle {{ prediction.modelVersion }}</span>
            </div>
          </div>
          <h2>Recommandations</h2>
          <ul class="recommendations">
            @for (recommendation of prediction.recommendations; track recommendation) {
              <li>{{ recommendation }}</li>
            } @empty {
              <li>Aucune recommandation disponible.</li>
            }
          </ul>
        </section>
        <p class="medical-note">
          Cette analyse est un repère de bien-être et ne constitue pas un diagnostic médical.
        </p>
      }
    </div>
  `,
})
export class PredictionDetailComponent implements OnInit {
  private readonly api = inject(WellnessApiService);
  private readonly route = inject(ActivatedRoute);
  prediction: Prediction | null = null;
  loading = true;
  error = '';
  ngOnInit(): void {
    this.route.paramMap
      .pipe(switchMap((params) => this.api.prediction(Number(params.get('id')))))
      .subscribe({
        next: (prediction) => {
          this.prediction = prediction;
          this.loading = false;
        },
        error: (error: { error?: { detail?: string }; message?: string }) => {
          this.error = error.error?.detail ?? error.message ?? 'Analyse introuvable.';
          this.loading = false;
        },
      });
  }
}
