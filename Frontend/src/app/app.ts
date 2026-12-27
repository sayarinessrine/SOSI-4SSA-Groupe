import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <header class="topbar">
      <a class="brand" routerLink="/"
        ><span class="brand-mark">s</span><span>SOSI <small>BIEN-ÊTRE</small></span></a
      >
      <nav aria-label="Navigation principale">
        <a routerLink="/" [routerLinkActiveOptions]="{ exact: true }" routerLinkActive="active"
          >Tableau de bord</a
        >
        <a routerLink="/questionnaire" routerLinkActive="active">Questionnaire</a>
        <a routerLink="/historique" routerLinkActive="active">Historique</a>
      </nav>
      <span class="profile-chip"><span class="online-dot"></span> Mon espace</span>
    </header>
    <main class="page-shell"><router-outlet /></main>
    <footer class="footer">SOSI · Prendre soin de soi, un jour à la fois.</footer>
  `,
})
export class App {}
