package com.mentalhealth.community.service;

import com.mentalhealth.community.dto.SignalementRequest;
import com.mentalhealth.community.exception.ConflitException;
import com.mentalhealth.community.model.*;
import com.mentalhealth.community.repository.PublicationRepository;
import com.mentalhealth.community.repository.SignalementRepository;
import com.mentalhealth.community.security.UtilisateurConnecte;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

class SignalementServiceTest {

    private final SignalementRepository signalementRepo = mock(SignalementRepository.class);
    private final PublicationRepository publicationRepo = mock(PublicationRepository.class);
    private final PublicationService publicationService = mock(PublicationService.class);
    private final ModerationService moderation = mock(ModerationService.class);
    private final UtilisateurConnecte utilisateur = mock(UtilisateurConnecte.class);
    private final SignalementService service =
            new SignalementService(signalementRepo, publicationRepo, publicationService, moderation, utilisateur);

    private final Publication publication = Publication.builder()
            .id("p1").groupeId("g1").auteurId("sara").titre("Titre").contenu("Texte").statut(StatutPublication.VISIBLE).build();
    private final Signalement signalement = Signalement.builder()
            .id("s1").publicationId("p1").signaleurId("ahmed").motif("Propos blessants").statut(StatutSignalement.EN_ATTENTE).build();
    private final SignalementRequest requete = new SignalementRequest("p1", "Propos blessants");

    @BeforeEach
    void preparer() {
        when(utilisateur.id()).thenReturn("ahmed");
        when(publicationService.lisible("p1")).thenReturn(publication);
        when(publicationRepo.findById("p1")).thenReturn(Optional.of(publication));
        when(signalementRepo.save(any())).thenAnswer(appel -> appel.getArgument(0));
        when(signalementRepo.findById("s1")).thenReturn(Optional.of(signalement));
        when(signalementRepo.findByPublicationIdAndStatut("p1", StatutSignalement.EN_ATTENTE)).thenReturn(List.of(signalement));
    }

    @Test
    @DisplayName("Seuil atteint : la publication est masquée automatiquement")
    void seuilAtteint() {
        when(moderation.seuilAtteint(anyInt())).thenReturn(true);
        assertEquals(StatutPublication.MASQUEE, service.create(requete).publicationStatut());
    }

    @Test
    @DisplayName("Seuil pas encore atteint : la publication reste visible")
    void seuilNonAtteint() {
        assertEquals(StatutPublication.VISIBLE, service.create(requete).publicationStatut());
        verify(publicationRepo, never()).save(any());
    }

    @Test
    @DisplayName("Signaler deux fois la même publication : 409")
    void dejaSignalee() {
        when(signalementRepo.existsByPublicationIdAndSignaleurId("p1", "ahmed")).thenReturn(true);
        assertThrows(ConflitException.class, () -> service.create(requete));
    }

    @Test
    @DisplayName("Signaler sa propre publication : 409")
    void saPropre() {
        when(utilisateur.id()).thenReturn("sara");
        assertThrows(ConflitException.class, () -> service.create(requete));
    }

    @Test
    @DisplayName("Signalement rejeté : la publication redevient visible")
    void rejet() {
        publication.setStatut(StatutPublication.MASQUEE);
        assertEquals(StatutPublication.VISIBLE, service.decide("s1", false).publicationStatut());
        assertEquals(StatutSignalement.REJETE, signalement.getStatut());
    }

    @Test
    @DisplayName("Traiter deux fois le même signalement : 409")
    void dejaTraite() {
        signalement.setStatut(StatutSignalement.ACCEPTE);
        assertThrows(ConflitException.class, () -> service.decide("s1", true));
    }
}
