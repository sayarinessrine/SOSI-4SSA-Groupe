import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard.component';
import { QuestionnaireComponent } from './pages/questionnaire.component';
import { HistoryComponent } from './pages/history.component';
import { PredictionDetailComponent } from './pages/prediction-detail.component';

export const routes: Routes = [
  { path: '', component: DashboardComponent, title: 'Tableau de bord · SOSI Bien-être' },
  {
    path: 'questionnaire',
    component: QuestionnaireComponent,
    title: 'Questionnaire · SOSI Bien-être',
  },
  { path: 'historique', component: HistoryComponent, title: 'Historique · SOSI Bien-être' },
  {
    path: 'analyses/:id',
    component: PredictionDetailComponent,
    title: 'Détail de l’analyse · SOSI Bien-être',
  },
  { path: '**', redirectTo: '' },
];
