// Les appels GET du front : chaque ligne = une route de la Gateway -> un microservice.
export interface Endpoint {
  key: string;
  title: string;
  service: string; // microservice qui repond (nom dans Eureka)
  path: string;    // route de la Gateway
}

export const ENDPOINTS: Endpoint[] = [
  { key: 'cycles', title: 'Mes cycles', service: 'CYCLE-SERVICE', path: '/api/cycles' },
  { key: 'centres', title: "Centres d'aide", service: 'CYCLE-SERVICE → AIDE-DON-SERVICE (OpenFeign)', path: '/api/symptomes/centres' },
  { key: 'traitements', title: 'Traitements', service: 'TREATMENTS-MEDICATIONS-SERVICE', path: '/api/traitements' },
  { key: 'medicaments', title: 'Médicaments', service: 'TREATMENTS-MEDICATIONS-SERVICE', path: '/api/medicaments' },
  { key: 'groupes', title: 'Groupes de soutien', service: 'COMMUNITY-SERVICE', path: '/api/groups' },
];
