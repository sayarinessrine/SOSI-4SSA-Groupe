package com.mentalhealth.community.service;

import com.mentalhealth.community.exception.AccesRefuseException;
import com.mentalhealth.community.exception.ConflitException;
import com.mentalhealth.community.exception.NotFoundException;
import com.mentalhealth.community.model.*;
import com.mentalhealth.community.repository.GroupeRepository;
import com.mentalhealth.community.repository.MembreGroupeRepository;
import com.mentalhealth.community.security.UtilisateurConnecte;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Règles d'adhésion. Les repositories sont simulés (mock) : pas besoin de MongoDB pour lancer ces tests. */
class MembreServiceTest {

    private final GroupeRepository groupeRepo = mock(GroupeRepository.class);
    private final MembreGroupeRepository membreRepo = mock(MembreGroupeRepository.class);
    private final UtilisateurConnecte utilisateur = mock(UtilisateurConnecte.class);
    private final MembreService service = new MembreService(groupeRepo, membreRepo, utilisateur);

    private final Groupe groupe = Groupe.builder().id("g1").nom("Stress").statut(StatutGroupe.ACTIF).createurId("sara").build();

    @BeforeEach
    void preparer() {
        when(utilisateur.id()).thenReturn("ahmed");
        when(groupeRepo.findById("g1")).thenReturn(Optional.of(groupe));
        when(membreRepo.save(any())).thenAnswer(appel -> appel.getArgument(0));
    }

    @Test
    @DisplayName("Rejoindre un groupe : on devient simple MEMBRE")
    void rejoindre() {
        assertEquals(RoleMembre.MEMBRE, service.join("g1").role());
    }

    @Test
    @DisplayName("Rejoindre deux fois : 409")
    void dejaMembre() {
        when(membreRepo.existsByGroupeIdAndUtilisateurId("g1", "ahmed")).thenReturn(true);
        assertThrows(ConflitException.class, () -> service.join("g1"));
        verify(membreRepo, never()).save(any());
    }

    @Test
    @DisplayName("Rejoindre un groupe archivé : 409")
    void groupeArchive() {
        groupe.setStatut(StatutGroupe.ARCHIVE);
        assertThrows(ConflitException.class, () -> service.join("g1"));
    }

    @Test
    @DisplayName("Rejoindre un groupe inconnu : 404")
    void groupeInconnu() {
        assertThrows(NotFoundException.class, () -> service.join("inconnu"));
    }

    @Test
    @DisplayName("Voir les membres sans être membre : 403")
    void membresConfidentiels() {
        assertThrows(AccesRefuseException.class, () -> service.members("g1"));
    }

    @Test
    @DisplayName("Exclure quelqu'un sans être administrateur du groupe : 403")
    void exclureSansDroit() {
        when(membreRepo.findByGroupeIdAndUtilisateurId("g1", "ahmed")).thenReturn(Optional.of(
                MembreGroupe.builder().groupeId("g1").utilisateurId("ahmed").role(RoleMembre.MEMBRE).build()));
        assertThrows(AccesRefuseException.class, () -> service.remove("g1", "ines"));
    }

    @Test
    @DisplayName("Le créateur ne peut pas quitter son groupe : 409")
    void createurNePartPas() {
        when(utilisateur.id()).thenReturn("sara");
        assertThrows(ConflitException.class, () -> service.remove("g1", "sara"));
    }
}
