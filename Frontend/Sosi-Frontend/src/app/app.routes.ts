import { Routes } from '@angular/router';
import { CyclePageComponent } from './cycle/cycle-page.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { SERVICES } from './services';
import { ServicePageComponent } from './service-page/service-page.component';

export const routes: Routes = [
  { path: '', component: DashboardComponent, title: 'SOSI · Accueil' },
  { path: 'cycle', component: CyclePageComponent, title: 'SOSI · Cycle menstruel' },
  ...SERVICES.filter((s) => s.key !== 'cycle').map((s) => ({
    path: s.route, component: ServicePageComponent, data: { key: s.key }, title: 'SOSI · ' + s.label,
  })),
  { path: '**', redirectTo: '' },
];
