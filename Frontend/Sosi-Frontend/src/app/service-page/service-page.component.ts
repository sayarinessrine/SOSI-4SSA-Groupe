import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { DataListComponent } from '../data-list.component';
import { SERVICES, ServiceDef } from '../services';

/** Page d'un microservice : titre + onglets (un GET par onglet). */
@Component({
  selector: 'app-service-page',
  imports: [DataListComponent],
  template: `
    @if (service(); as s) {
      <section class="card intro">
        <h2>{{ s.icon }} {{ s.label }}</h2>
        <p class="hint">{{ s.description }}</p>
        <p class="hint">Service Eureka : <code>{{ s.eureka }}</code> · lecture seule (GET) via l'API Gateway</p>
      </section>
      <div class="subtabs">
        @for (t of s.tabs; track t.path; let i = $index) {
          <button [class.active]="tab() === i" (click)="tab.set(i)">{{ t.label }}</button>
        }
      </div>
      @let t = s.tabs[tab()];
      <app-data-list [path]="t.path" [hint]="t.hint ?? ''" [idField]="t.idField ?? 'id'" [details]="t.details ?? []" />
    }
  `,
})
export class ServicePageComponent {
  protected readonly service = signal<ServiceDef | undefined>(
    SERVICES.find((s) => s.key === inject(ActivatedRoute).snapshot.data['key']),
  );
  protected readonly tab = signal(0);
}
