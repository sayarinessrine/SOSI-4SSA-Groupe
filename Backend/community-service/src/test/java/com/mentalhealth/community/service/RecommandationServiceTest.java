package com.mentalhealth.community.service;

import com.mentalhealth.community.client.AnalyseStress;
import com.mentalhealth.community.client.BienEtreClient;
import com.mentalhealth.community.dto.GroupeResponse;
import com.mentalhealth.community.dto.RecommandationResponse;
import com.mentalhealth.community.model.*;
import com.mentalhealth.community.repository.GroupeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RecommandationServiceTest {

    private final BienEtreClient bienEtre = mock(BienEtreClient.class);
    private final GroupeRepository groupeRepo = mock(GroupeRepository.class);
    private final GroupeService groupeService = mock(GroupeService.class);
    private final RecommandationService service = new RecommandationService(bienEtre, groupeRepo, groupeService);

    @BeforeEach
    void preparer() {
        Groupe stress = Groupe.builder().id("stress").theme(Theme.STRESS_ANXIETE).build();
        Groupe sommeil = Groupe.builder().id("sommeil").theme(Theme.BIEN_ETRE).build();
        when(groupeRepo.findByStatut(StatutGroupe.ACTIF)).thenReturn(List.of(stress, sommeil));
        when(groupeService.versReponse(any())).thenAnswer(appel -> {
            Groupe g = appel.getArgument(0);
            return GroupeResponse.de(g, g.getId().equals("sommeil") ? 9 : 2, null);
        });
    }

    @Test
    @DisplayName("Stress négatif : on conseille les groupes sur le stress")
    void detresse() {
        when(bienEtre.maDerniereAnalyse()).thenReturn(new AnalyseStress("DISTRESS", false));
        RecommandationResponse r = service.pourMoi();
        assertTrue(r.personnalise());
        assertEquals(List.of("stress"), r.groupes().stream().map(GroupeResponse::id).toList());
    }

    @Test
    @DisplayName("Service Bien-être arrêté : repli sur les groupes les plus populaires")
    void panne() {
        when(bienEtre.maDerniereAnalyse()).thenReturn(AnalyseStress.INDISPONIBLE);
        RecommandationResponse r = service.pourMoi();
        assertFalse(r.personnalise());
        assertEquals(List.of("sommeil", "stress"), r.groupes().stream().map(GroupeResponse::id).toList());
    }

    @Test
    @DisplayName("Aucune analyse (404 du service Bien-être) : repli aussi, avec une invitation à remplir le questionnaire")
    void aucuneAnalyse() {
        when(bienEtre.maDerniereAnalyse()).thenReturn(new AnalyseStress(null, false));
        RecommandationResponse r = service.pourMoi();
        assertFalse(r.personnalise());
        assertTrue(r.motif().contains("questionnaire"));
    }
}
