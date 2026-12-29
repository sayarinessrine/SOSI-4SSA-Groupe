import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Questionnaire } from '../models';
import { WellnessApiService } from '../wellness-api.service';

type Field = { key: keyof Questionnaire; label: string };

@Component({
  selector: 'app-questionnaire',
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="narrow-shell">
      <a class="back-link" routerLink="/">← Retour au tableau de bord</a>
      <p class="eyebrow">QUESTIONNAIRE DE BIEN-ÊTRE</p>
      <h1>Comment allez-vous ces derniers temps ?</h1>
      <p class="lede">
        Répondez selon ce que vous avez ressenti récemment. Vos réponses sont privées et servent à
        votre suivi personnel.
      </p>
      @if (error) {
        <div class="notice notice-error">{{ error }}</div>
      }
      <form class="questionnaire-form" [formGroup]="form" (ngSubmit)="submit()">
        <section class="panel form-panel">
          <div class="panel-heading">
            <div>
              <p class="eyebrow">VOTRE PROFIL</p>
              <h2>Quelques repères</h2>
            </div>
            <span class="optional-label">Facultatif</span>
          </div>
          <div class="profile-fields">
            <label
              >Âge (facultatif)<input
                type="number"
                formControlName="age"
                min="10"
                max="100"
                placeholder="Votre âge" /></label
            ><label
              >Genre (facultatif)<select formControlName="gender">
                <option value="">Je préfère ne pas préciser</option>
                <option value="FEMME">Femme</option>
                <option value="HOMME">Homme</option>
              </select></label
            >
          </div>
        </section>
        @for (group of groups; track group.title; let i = $index) {
          <section class="panel form-panel">
            <div class="panel-heading">
              <div>
                <p class="eyebrow">ÉTAPE {{ i + 1 }} / 2</p>
                <h2>{{ group.title }}</h2>
                <p class="muted">{{ group.intro }}</p>
              </div>
            </div>
            <div class="question-list">
              @for (field of group.fields; track field.key) {
                <label class="question-row"
                  >{{ field.label
                  }}<select [formControlName]="field.key">
                    <option [ngValue]="null">Choisir une réponse</option>
                    @for (choice of choices; track choice.value) {
                      <option [ngValue]="choice.value">{{ choice.label }}</option>
                    }
                  </select></label
                >
              }
            </div>
          </section>
        }
        <div class="form-actions">
          <span class="muted">Échelle de 1 (jamais) à 5 (très souvent)</span
          ><button
            class="button button-primary"
            type="submit"
            [disabled]="form.invalid || submitting"
          >
            {{ submitting ? 'Analyse en cours…' : 'Analyser mes réponses →' }}
          </button>
        </div>
      </form>
    </div>
  `,
})
export class QuestionnaireComponent {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(WellnessApiService);
  private readonly router = inject(Router);
  submitting = false;
  error = '';
  readonly choices = [1, 2, 3, 4, 5].map((value) => ({
    value,
    label: `${value} — ${['Jamais / pas du tout', 'Rarement', 'Parfois', 'Souvent', 'Très souvent / beaucoup'][value - 1]}`,
  }));
  readonly groups: Array<{ title: string; intro: string; fields: Field[] }> = [
    {
      title: 'Ressenti & symptômes',
      intro: 'Évaluez les sensations et difficultés vécues.',
      fields: [
        { key: 'stressExperience', label: 'À quel point vous sentez-vous stressé(e) ?' },
        { key: 'anxietyTension', label: 'Anxiété ou tension' },
        { key: 'sleepProblems', label: 'Problèmes de sommeil' },
        { key: 'restlessness', label: 'Agitation ou nervosité' },
        { key: 'headaches', label: 'Maux de tête' },
        { key: 'irritability', label: 'Irritabilité' },
        { key: 'concentrationProblems', label: 'Difficultés de concentration' },
        { key: 'sadnessLowMood', label: 'Tristesse ou moral bas' },
        { key: 'healthIssues', label: 'Problèmes de santé' },
        { key: 'lonelinessIsolation', label: 'Solitude ou isolement' },
      ],
    },
    {
      title: 'Votre environnement',
      intro: 'Évaluez les pressions autour de vous.',
      fields: [
        { key: 'academicOverload', label: 'Surcharge d’études' },
        { key: 'peerCompetition', label: 'Compétition entre camarades' },
        { key: 'relationshipStress', label: 'Stress relationnel' },
        { key: 'workEnvironment', label: 'Environnement de travail stressant' },
        { key: 'lackRelaxationTime', label: 'Manque de temps de détente' },
        { key: 'homeEnvironment', label: 'Environnement familial stressant' },
        { key: 'classAttendance', label: 'Assiduité en cours' },
        { key: 'weightChanges', label: 'Changements de poids' },
      ],
    },
  ];
  readonly form = this.fb.group({
    gender: this.fb.control<'HOMME' | 'FEMME' | ''>(''),
    age: this.fb.control<number | null>(null, [Validators.min(10), Validators.max(100)]),
    stressExperience: this.fb.control<number | null>(null, Validators.required),
    anxietyTension: this.fb.control<number | null>(null, Validators.required),
    sleepProblems: this.fb.control<number | null>(null, Validators.required),
    restlessness: this.fb.control<number | null>(null, Validators.required),
    headaches: this.fb.control<number | null>(null, Validators.required),
    irritability: this.fb.control<number | null>(null, Validators.required),
    concentrationProblems: this.fb.control<number | null>(null, Validators.required),
    sadnessLowMood: this.fb.control<number | null>(null, Validators.required),
    healthIssues: this.fb.control<number | null>(null, Validators.required),
    lonelinessIsolation: this.fb.control<number | null>(null, Validators.required),
    academicOverload: this.fb.control<number | null>(null, Validators.required),
    peerCompetition: this.fb.control<number | null>(null, Validators.required),
    relationshipStress: this.fb.control<number | null>(null, Validators.required),
    workEnvironment: this.fb.control<number | null>(null, Validators.required),
    lackRelaxationTime: this.fb.control<number | null>(null, Validators.required),
    homeEnvironment: this.fb.control<number | null>(null, Validators.required),
    classAttendance: this.fb.control<number | null>(null, Validators.required),
    weightChanges: this.fb.control<number | null>(null, Validators.required),
  });

  submit(): void {
    if (this.form.invalid || this.submitting) return;
    this.submitting = true;
    const data = this.form.getRawValue();
    const questionnaire = { ...data, gender: data.gender || null } as Questionnaire;
    this.api.submitQuestionnaire(questionnaire).subscribe({
      next: (prediction) => {
        this.router.navigate(['/analyses', prediction.id]);
      },
      error: (error: { error?: { detail?: string }; message?: string }) => {
        this.error =
          error.error?.detail ?? error.message ?? 'Impossible d’envoyer le questionnaire.';
        this.submitting = false;
      },
    });
  }
}
