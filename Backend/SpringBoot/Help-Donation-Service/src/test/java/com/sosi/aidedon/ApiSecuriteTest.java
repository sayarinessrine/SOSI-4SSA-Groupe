package com.sosi.aidedon;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * L'application complète avec la sécurité activée (base H2, sans Eureka ni RabbitMQ).
 * Seule la vérification de la signature est simulée : les rôles sont lus comme dans un vrai token du realm "sosi".
 */
@SpringBootTest(properties = {"sosi.security.enabled=true", "spring.cloud.config.enabled=false"})
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class ApiSecuriteTest {

    private static final String API = "/api/aide-don";
    private static final String DEMANDE = """
            {"typeDemande":"SANG","region":"Tunis","groupeSanguin":"A_POS","urgence":"CRITIQUE","idCentre":%s}""";

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;
    @MockBean
    JwtDecoder jwtDecoder;

    @BeforeEach
    void tokens() {
        when(jwtDecoder.decode(anyString())).thenThrow(new BadJwtException("signature invalide"));
        // doReturn évite de rejouer l'exception ci-dessus
        org.mockito.Mockito.doReturn(jwt("sara", "Sara Trabelsi", "user")).when(jwtDecoder).decode("sara");
        org.mockito.Mockito.doReturn(jwt("ali", "Ali Test", "user")).when(jwtDecoder).decode("ali");
        org.mockito.Mockito.doReturn(jwt("admin1", "Admin Sosi", "admin")).when(jwtDecoder).decode("admin");
    }

    private static Jwt jwt(String login, String nom, String role) {
        return Jwt.withTokenValue(login).header("alg", "RS256").subject("id-" + login)
                .claim("preferred_username", login).claim("name", nom)
                .claim("resource_access", Map.of("api-gateway", Map.of("roles", List.of(role))))
                .build();
    }

    private static MockHttpServletRequestBuilder avec(String token, MockHttpServletRequestBuilder req) {
        return req.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }

    private JsonNode corps(MockHttpServletRequestBuilder req, int statut) throws Exception {
        return json.readTree(mvc.perform(req).andExpect(status().is(statut)).andReturn().getResponse().getContentAsByteArray());
    }

    @Test
    void sansTokenOuTokenInvalide401() throws Exception {
        mvc.perform(get(API + "/demandes")).andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
        mvc.perform(avec("faux", get(API + "/demandes"))).andExpect(status().isUnauthorized());
    }

    @Test
    void mauvaisRole403EtAdmin200() throws Exception {
        mvc.perform(avec("sara", get(API + "/statistiques"))).andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403));
        mvc.perform(avec("sara", get(API + "/urgences/actives"))).andExpect(status().isForbidden());
        mvc.perform(avec("admin", get(API + "/statistiques"))).andExpect(status().isOk());
    }

    @Test
    void centresPublicsMaisEcritureReserveeALAdmin() throws Exception {
        String centre = """
                {"nom":"Centre Test","adresse":"Bizerte","region":"Bizerte","telephone":"+216 72 000 000"}""";
        mvc.perform(get(API + "/centres")).andExpect(status().isOk());
        mvc.perform(avec("sara", post(API + "/centres")).content(centre)).andExpect(status().isForbidden());
        mvc.perform(avec("admin", post(API + "/centres")).content(centre)).andExpect(status().isCreated());
    }

    @Test
    void sosAvecServiceMedicalArreteProposeLeSamu() throws Exception {
        mvc.perform(avec("sara", post(API + "/urgences")).content("{\"message\":\"Chute\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nomUtilisateur").value("Sara Trabelsi"))
                .andExpect(jsonPath("$.hopitaux[0].tel").value("190"));
    }

    @Test
    void seulLAuteurModifieSaDemandeEtSeulementSiElleEstOuverte() throws Exception {
        String corps = DEMANDE.formatted("null");
        long id = corps(avec("sara", post(API + "/demandes")).content(corps), 201).get("idDemande").asLong();
        String url = API + "/demandes/" + id;

        mvc.perform(avec("ali", put(url)).content(corps)).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value(startsWith("Seul l'auteur")));
        mvc.perform(avec("sara", put(url)).content(corps.replace("Tunis", "Sfax"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.region").value("Sfax"));
        mvc.perform(avec("sara", patch(url + "/statut")).content("{\"statut\":\"FERMEE\"}")).andExpect(status().isOk());
        mvc.perform(avec("sara", put(url)).content(corps)).andExpect(status().isConflict());
    }

    @Test
    void supprimerUnCentreUtilise409() throws Exception {
        long centre = corps(avec("admin", post(API + "/centres")).content("""
                {"nom":"Centre Utilisé","adresse":"Tunis","region":"Tunis","telephone":"+216 71 000 000"}"""), 201)
                .get("idCentre").asLong();
        mvc.perform(avec("sara", post(API + "/demandes")).content(DEMANDE.formatted(centre))).andExpect(status().isCreated());
        mvc.perform(avec("admin", delete(API + "/centres/" + centre))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void erreursDeSaisieEnProblemDetail() throws Exception {
        mvc.perform(avec("sara", post(API + "/demandes")).content("{}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs").exists());
        mvc.perform(avec("sara", get(API + "/donneurs/compatibles"))).andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(avec("sara", get(API + "/demandes/9999"))).andExpect(status().isNotFound());
    }

    @Test
    void documentationPubliqueAvecCodesExemplesEtSecurite() throws Exception {
        mvc.perform(get(API + "/swagger-ui/index.html")).andExpect(status().isOk());
        JsonNode doc = corps(get(API + "/v3/api-docs"), 200);
        assertThat(doc.at("/servers/0/url").asText()).isEqualTo("/");
        assertThat(doc.at("/components/securitySchemes/keycloak/scheme").asText()).isEqualTo("bearer");
        assertThat(doc.at("/components/schemas/DemandeDonRequest/example/region").asText()).isEqualTo("Tunis");
        JsonNode codes = doc.path("paths").path(API + "/demandes/{id}").path("put").path("responses");
        assertThat(codes.has("200") && codes.has("400") && codes.has("401") && codes.has("404") && codes.has("409")).isTrue();
        assertThat(doc.path("paths").path(API + "/statistiques").path("get").path("responses").has("403")).isTrue();
    }
}
