// Le navigateur appelle toujours le serveur du front, qui redirige :
//   /gateway/... -> API Gateway (8087)     /auth/... -> Keycloak (8180)
// Redirections : proxy.conf.json (npm start) et nginx.conf (Docker).
export const environment = {
  demo: false,
  gatewayUrl: '/gateway',
  keycloakUrl: '/auth',
  realm: 'sosi',
  clientId: 'api-gateway',
};
