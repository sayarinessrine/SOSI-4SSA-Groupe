// Cartes de l'accueil : un GET vers chaque microservice (preuve que le front les atteint tous par la Gateway).
export interface Endpoint {
  key: string;
  title: string;
  service: string; // microservice qui repond (nom dans Eureka)
  path: string;    // route de la Gateway
  route: string;   // page du front
}

export const ENDPOINTS: Endpoint[] = [
  { key: 'cycles', title: 'Cycles', service: 'CYCLE-SERVICE', path: '/api/cycles', route: '/cycle' },
  { key: 'bien-etre', title: 'Bien-être', service: 'WELLNESS-SERVICE (Symfony)', path: '/api/bien-etre/predictions/mes', route: '/bien-etre' },
  { key: 'hopitaux', title: 'Hôpitaux', service: 'MEDICAL-SERVICES-SERVICE', path: '/api/hopitaux', route: '/medical' },
  { key: 'traitements', title: 'Traitements', service: 'TREATMENTS-MEDICATIONS-SERVICE', path: '/api/traitements', route: '/traitements' },
  { key: 'centres-don', title: 'Centres de don', service: 'AIDE-DON-SERVICE', path: '/api/aide-don/centres', route: '/aide-don' },
  { key: 'groupes', title: 'Groupes de soutien', service: 'COMMUNITY-SERVICE', path: '/api/groups', route: '/communaute' },
  { key: 'centres', title: "Centres d'aide (via Cycle)", service: 'CYCLE-SERVICE → AIDE-DON-SERVICE (OpenFeign)', path: '/api/symptomes/centres', route: '/cycle' },
];
