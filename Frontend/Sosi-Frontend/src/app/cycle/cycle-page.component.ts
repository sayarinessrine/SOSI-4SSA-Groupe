import { Component, signal } from '@angular/core';
import { CentresComponent } from '../centres/centres.component';
import { CyclesComponent } from '../cycles/cycles.component';
import { SymptomesComponent } from '../symptomes/symptomes.component';

/** Service Cycle : le seul avec un CRUD complet (cycles, symptomes) + prediction + centres (OpenFeign). */
@Component({
  selector: 'app-cycle-page',
  imports: [CyclesComponent, SymptomesComponent, CentresComponent],
  template: `
    <section class="card intro">
      <h2>📅 Cycle menstruel</h2>
      <p class="hint">Service Eureka : <code>CYCLE-SERVICE</code> · CRUD complet (écriture réservée au rôle admin) · prédiction (RabbitMQ) · centres d'aide (OpenFeign vers AIDE-DON-SERVICE)</p>
    </section>
    <div class="subtabs">
      @for (t of tabs; track t) { <button [class.active]="tab() === t" (click)="tab.set(t)">{{ t }}</button> }
    </div>
    @switch (tab()) {
      @case ('Cycles') { <app-cycles /> }
      @case ('Symptômes') { <app-symptomes /> }
      @case ('Centres d\\'aide') { <app-centres /> }
    }
  `,
})
export class CyclePageComponent {
  protected readonly tabs = ['Cycles', 'Symptômes', "Centres d'aide"];
  protected readonly tab = signal('Cycles');
}
