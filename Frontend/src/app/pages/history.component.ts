import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Prediction } from '../models';
import { WellnessApiService } from '../wellness-api.service';

@Component({
  selector: 'app-history',
  imports: [CommonModule, RouterLink],
  template: `
    <section class="hero-row">
      <div>
        <p class="eyebrow">VOTRE PARCOURS</p>
        <h1>Historique des analyses</h1>
        <p class="lede">Retrouvez vos bilans et observez votre évolution.</p>
      </div>
      <a class="button button-primary" routerLink="/questionnaire">＋ Nouveau bilan</a>
    </section>
    @if (error) {
      <div class="notice notice-error">{{ error }}</div>
    } @else if (loading) {
      <div class="panel loading">Chargement de votre historique…</div>
    } @else {
      <section class="panel history-panel">
        @if (predictions.length) {
          <div class="history-list">
            @for (prediction of predictions; track prediction.id) {
              <a class="history-item" [routerLink]="['/analyses', prediction.id]"
                ><span class="history-date"
                  ><strong>{{ prediction.createdAt | date: 'dd' }}</strong
                  ><small>{{ prediction.createdAt | date: 'MM/yyyy' }}</small></span
                ><span class="history-info"
                  ><strong>{{ prediction.predictedLabel }}</strong
                  ><small
                    >Analyse personnelle · confiance
                    {{ prediction.confidenceScore * 100 | number: '1.0-0' }} %</small
                  ></span
                ><span class="history-score"
                  >{{ prediction.scoreStress | number: '1.0-0' }}<small>/100</small></span
                ><span class="history-arrow">→</span></a
              >
            }
          </div>
        } @else {
          <div class="empty-state">
            <span class="empty-icon">◷</span>
            <h2>Aucune analyse pour le moment</h2>
            <p>Votre historique apparaîtra après votre premier questionnaire.</p>
            <a class="button button-primary" routerLink="/questionnaire">Faire mon premier bilan</a>
          </div>
        }
      </section>
    }
  `,
})
export class HistoryComponent implements OnInit {
  private readonly api = inject(WellnessApiService);
  predictions: Prediction[] = [];
  loading = true;
  error = '';
  ngOnInit(): void {
    this.api.myPredictions().subscribe({
      next: (predictions) => {
        this.predictions = predictions;
        this.loading = false;
      },
      error: (error: { message?: string }) => {
        this.error = error.message ?? 'Erreur réseau.';
        this.loading = false;
      },
    });
  }
}
