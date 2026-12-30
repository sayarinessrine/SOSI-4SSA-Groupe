import { Routes } from '@angular/router';
import { CommunauteComponent } from './communaute/communaute.component';
import { CyclePageComponent } from './cycle/cycle-page.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { SERVICES } from './services';
import { ServicePageComponent } from './service-page/service-page.component';

export const routes: Routes = [
  { path: '', component: DashboardComponent, title: 'SOSI · Accueil' },
  { path: 'cycle', component: CyclePageComponent, title: 'SOSI · Cycle menstruel' },
  { path: 'communaute', component: CommunauteComponent, title: 'SOSI · Communauté' },
  ...SERVICES.filter((s) => s.key !== 'cycle' && s.key !== 'communaute').map((s) => ({
    path: s.route, component: ServicePageComponent, data: { key: s.key }, title: 'SOSI · ' + s.label,
  })),
  { path: '**', redirectTo: '' },
];
