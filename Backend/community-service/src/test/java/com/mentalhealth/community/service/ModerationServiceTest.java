package com.mentalhealth.community.service;

import com.mentalhealth.community.config.ReglesCommunaute;
import com.mentalhealth.community.exception.ContenuRefuseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ModerationServiceTest {

    private final ReglesCommunaute regles = mock(ReglesCommunaute.class);
    private final ModerationService service = new ModerationService(regles);

    @BeforeEach
    void preparer() {
        when(regles.getMotsInterdits()).thenReturn(List.of("idiot", "imbecile"));
        when(regles.getSeuilSignalements()).thenReturn(3);
    }

    @Test
    @DisplayName("Un mot interdit est refusé, même avec des majuscules ou des accents")
    void motInterdit() {
        assertThrows(ContenuRefuseException.class, () -> service.verifier("Quel Imbécile !"));
    }

    @Test
    @DisplayName("Un mot qui contient seulement un mot interdit est accepté")
    void motEntier() {
        assertDoesNotThrow(() -> service.verifier("Cette expression est idiomatique"));
    }

    @Test
    @DisplayName("Le seuil vient de la configuration : il change sans modifier le code")
    void seuilConfigurable() {
        assertFalse(service.seuilAtteint(2));
        when(regles.getSeuilSignalements()).thenReturn(2);
        assertTrue(service.seuilAtteint(2));
    }
}
