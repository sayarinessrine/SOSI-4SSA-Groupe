// =====================================================================
//  SOSI - Front Cycle : LIENS VERS LES MICROSERVICES
//  Le navigateur appelle toujours le MEME serveur (celui du front).
//  Ce serveur redirige ensuite (proxy) vers le bon service :
//
//     /gateway/...  ->  API Gateway   http://api-gateway:8087   (en local : http://localhost:8087)
//     /auth/...     ->  Keycloak      http://keycloak:8180      (en local : http://localhost:8180)
//
//  La redirection est definie dans :  proxy.conf.json (ng serve)  et  nginx.conf (Docker).
//  La Gateway verifie le token puis envoie la requete au bon microservice (via Eureka).
// =====================================================================
export const environment = {
  gatewayUrl: '/gateway',   // API Gateway  (point d'entree unique des microservices)
  keycloakUrl: '/auth',     // Keycloak     (authentification : demande du token)
  realm: 'sosi',
  clientId: 'api-gateway',
};
