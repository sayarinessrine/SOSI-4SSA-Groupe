// Les microservices affiches dans la barre de navigation.
// Chaque onglet = un GET vers une route de l'API Gateway (qui l'envoie au bon microservice via Eureka).
export interface DetailLink { label: string; path: string; }          // {id} est remplace par l'identifiant de l'element
export interface Tab {
  label: string;
  path: string;                 // route de la Gateway
  hint?: string;
  idField?: string;             // champ identifiant (pour les liens de detail)
  details?: DetailLink[];
}
export interface ServiceDef {
  key: string;
  route: string;                // adresse dans le front : /<route>
  label: string;
  icon: string;
  eureka: string;               // nom dans Eureka
  description: string;
  tabs: Tab[];                  // vide pour Cycle (page dediee avec CRUD complet)
}

export const SERVICES: ServiceDef[] = [
  { key: 'cycle', route: 'cycle', label: 'Cycle menstruel', icon: '📅', eureka: 'CYCLE-SERVICE',
    description: 'Cycles, symptômes, prédictions (CRUD complet) et centres d\'aide.', tabs: [] },
  { key: 'bien-etre', route: 'bien-etre', label: 'Bien-être', icon: '🧘', eureka: 'WELLNESS-SERVICE (Symfony)',
    description: 'Analyses de stress de l\'utilisatrice connectée (service Symfony, identité transmise par la Gateway).',
    tabs: [
      { label: 'Mes analyses', path: '/api/bien-etre/predictions/mes' },
      { label: 'Évolution', path: '/api/bien-etre/predictions/mes/evolution' },
      { label: 'Statistiques (admin)', path: '/api/bien-etre/statistiques', hint: 'Réservé au rôle admin : un utilisateur obtient 403.' },
    ] },
  { key: 'medical', route: 'medical', label: 'Médical', icon: '🏥', eureka: 'MEDICAL-SERVICES-SERVICE',
    description: 'Hôpitaux, rendez-vous et analyses.',
    tabs: [
      { label: 'Hôpitaux', path: '/api/hopitaux' },
      { label: 'Rendez-vous', path: '/api/rendez-vous' },
      { label: 'Analyses', path: '/api/analyses' },
    ] },
  { key: 'traitements', route: 'traitements', label: 'Traitements', icon: '💊', eureka: 'TREATMENTS-MEDICATIONS-SERVICE',
    description: 'Traitements, médicaments et rappels.',
    tabs: [
      { label: 'Traitements', path: '/api/traitements' },
      { label: 'Médicaments', path: '/api/medicaments' },
      { label: 'Rappels', path: '/api/rappels' },
    ] },
  { key: 'aide-don', route: 'aide-don', label: 'Aide & Don', icon: '🩸', eureka: 'AIDE-DON-SERVICE',
    description: 'Centres de don, contacts d\'urgence, urgences et statistiques.',
    tabs: [
      { label: 'Centres', path: '/api/aide-don/centres' },
      { label: 'Contacts d\'urgence', path: '/api/aide-don/contacts' },
      { label: 'Urgences actives', path: '/api/aide-don/urgences/actives' },
      { label: 'Statistiques', path: '/api/aide-don/statistiques' },
    ] },
  { key: 'communaute', route: 'communaute', label: 'Communauté', icon: '👥', eureka: 'COMMUNITY-SERVICE',
    description: 'Groupes de soutien, membres et publications.',
    tabs: [
      { label: 'Groupes de soutien', path: '/api/groups', idField: 'id',
        details: [
          { label: 'Membres', path: '/api/groups/{id}/members' },
          { label: 'Publications', path: '/api/groups/{id}/posts' },
        ] },
    ] },
];
