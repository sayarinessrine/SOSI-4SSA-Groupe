import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Evolution, Prediction } from '../models';
import { WellnessApiService } from '../wellness-api.service';

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule, RouterLink],
  template: `
    <section class="hero-row">
      <div>
        <p class="eyebrow">VOTRE ESPACE BIEN-ÊTRE</p>
        <h1>Bonjour, prenez un instant pour vous.</h1>
        <p class="lede">Suivez votre équilibre et avancez à votre rythme.</p>
      </div>
      <a class="button button-primary" routerLink="/questionnaire"
        ><span>＋</span> Faire le point</a
      >
    </section>
    @if (error) {
      <div class="notice notice-error">
        <strong>Connexion au backend impossible.</strong><br />{{ error }}
        <p>Vérifiez que le service Spring Boot tourne sur le port 8086.</p>
      </div>
    } @else if (loading) {
      <div class="panel loading">Chargement de votre suivi…</div>
    } @else {
      <div class="stat-grid">
        <article class="stat-card">
          <span class="stat-label">ANALYSES RÉALISÉES</span><strong>{{ predictions.length }}</strong
          ><span class="stat-note">dans votre historique</span>
        </article>
        <article class="stat-card">
          <span class="stat-label">DERNIER SCORE</span
          ><strong
            >{{ latest ? (latest.scoreStress | number: '1.0-0') : '—'
            }}<small>{{ latest ? '/ 100' : '' }}</small></strong
          ><span class="stat-note">{{
            latest?.predictedLabel || 'Commencez votre premier bilan'
          }}</span>
        </article>
        <article class="stat-card">
          <span class="stat-label">TENDANCE</span
          ><strong class="trend-value">{{ trendIcon }}</strong
          ><span class="stat-note">{{ trendLabel }}</span>
        </article>
      </div>
      <section class="content-grid">
        <article class="panel main-panel">
          <div class="panel-heading">
            <div>
              <p class="eyebrow">SUIVI PERSONNEL</p>
              <h2>Votre dernière analyse</h2>
            </div>
            <a class="text-link" routerLink="/historique">Voir l’historique →</a>
          </div>
          @if (latest) {
            <div class="result-row">
              <div class="score-ring">
                <span>{{ latest.scoreStress | number: '1.0-0' }}</span
                ><small>/100</small>
              </div>
              <div class="result-copy">
                <span class="pill" [ngClass]="'pill-' + latest.predictedStressType.toLowerCase()">{{
                  latest.predictedLabel
                }}</span>
                <p>Analyse du {{ latest.createdAt | date: 'dd/MM/yyyy à HH:mm' }}</p>
                <span class="muted"
                  >Confiance du modèle :
                  {{ latest.confidenceScore * 100 | number: '1.0-0' }} %</span
                >
              </div>
            </div>
            <h3>Quelques pistes pour vous</h3>
            <ul class="recommendations">
              @for (recommendation of latest.recommendations; track recommendation) {
                <li>{{ recommendation }}</li>
              }
            </ul>
            <a class="button button-light" [routerLink]="['/analyses', latest.id]"
              >Voir le détail</a
            >
          } @else {
            <div class="empty-state">
              <span class="empty-icon">✳</span>
              <h3>Votre suivi commence ici</h3>
              <p>
                Répondez à quelques questions pour obtenir une première analyse de votre bien-être.
              </p>
              <a class="button button-primary" routerLink="/questionnaire"
                >Commencer le questionnaire</a
              >
            </div>
          }
        </article>
        <aside class="panel aside-panel">
          <p class="eyebrow">UN PETIT RAPPEL</p>
          <h2>Le bien-être se construit pas à pas.</h2>
          <p class="muted">
            Votre questionnaire est un outil de suivi personnel. Il ne remplace pas l’avis d’un
            professionnel de santé.
          </p>
          <div class="aside-decoration">✦</div>
          <a class="text-link" routerLink="/questionnaire">Faire un nouveau point →</a>
        </aside>
      </section>
    }
  `,
})
export class DashboardComponent implements OnInit {
  private readonly api = inject(WellnessApiService);
  predictions: Prediction[] = [];
  evolution: Evolution | null = null;
  loading = true;
  error = '';

  ngOnInit(): void {
    forkJoin({ predictions: this.api.myPredictions(), evolution: this.api.evolution() }).subscribe({
      next: (result) => {
        this.predictions = result.predictions;
        this.evolution = result.evolution;
        this.loading = false;
      },
      error: (error: { message?: string }) => {
        this.error = error.message ?? 'Une erreur réseau est survenue.';
        this.loading = false;
      },
    });
  }

  get latest(): Prediction | null {
    return this.predictions[0] ?? null;
  }
  get trendIcon(): string {
    return this.evolution?.tendance === 'EN_BAISSE'
      ? '↘'
      : this.evolution?.tendance === 'EN_HAUSSE'
        ? '↗'
        : this.evolution?.tendance === 'STABLE'
          ? '→'
          : '—';
  }
  get trendLabel(): string {
    return this.evolution?.tendance && this.evolution.tendance !== 'PAS_ASSEZ_DE_DONNEES'
      ? this.evolution.tendance.replaceAll('_', ' ').toLowerCase()
      : 'Aucune donnée';
  }
}
