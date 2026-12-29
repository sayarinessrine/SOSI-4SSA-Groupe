// Mode démo (npm run demo) : le front parle directement au service Aide & Don (8084),
// sans Keycloak ni Gateway. Seulement pour voir les pages sur son PC.
export const environment = {
  demo: true,
  gatewayUrl: '/gateway',
  keycloakUrl: '/auth',
  realm: 'sosi',
  clientId: 'api-gateway',
};
