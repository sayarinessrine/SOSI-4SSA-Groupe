package com.sosi.aidedon.service;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.sosi.aidedon.entity.Donneur;
import com.sosi.aidedon.entity.Notification;
import com.sosi.aidedon.exception.ResourceNotFoundException;
import com.sosi.aidedon.messaging.DemandeDonEvent;
import com.sosi.aidedon.messaging.RabbitConfig;
import com.sosi.aidedon.messaging.UrgenceEvent;
import com.sosi.aidedon.repository.DonneurRepository;
import com.sosi.aidedon.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConverter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    NotificationRepository repository;
    @Mock
    DonneurRepository donneurRepository;
    @InjectMocks
    NotificationService service;

    private static DemandeDonEvent demande(String type) {
        return new DemandeDonEvent(type, 5L, "SANG", "Tunis", "A+", null, "CRITIQUE", "OUVERTE",
                List.of(new DemandeDonEvent.DonneurCible(1L, "Sara", "20", "O-"),
                        new DemandeDonEvent.DonneurCible(2L, "Sans compte", "21", "O-")), LocalDateTime.now());
    }

    private static UrgenceEvent sos(List<UrgenceEvent.Contact> contacts) {
        return new UrgenceEvent("URGENCE_DECLENCHEE", 7L, "u1", "Sara", "Chute", null, null, null,
                "EN_ATTENTE", contacts, LocalDateTime.now());
    }

    @Test
    void seulsLesDonneursAvecUnCompteSontNotifies() {
        when(donneurRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(
                Donneur.builder().idDonneur(1L).userId("u1").build(), Donneur.builder().idDonneur(2L).build()));
        assertThat(service.notifierDonneurs(demande("DEMANDE_CREEE"))).isEqualTo(1);
    }

    @Test
    void unChangementDeStatutNeNotifiePasLesDonneurs() {
        assertThat(service.notifierDonneurs(demande("DEMANDE_STATUT_CHANGE"))).isZero();
        verify(repository, never()).saveAll(anyList());
    }

    @Test
    void leSosListeLesContactsAPrevenir() {
        service.notifierAuteurSos(sos(List.of(new UrgenceEvent.Contact("Maman", "mère", "22", null))));
        ArgumentCaptor<Notification> n = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(n.capture());
        assertThat(n.getValue().getUserId()).isEqualTo("u1");
        assertThat(n.getValue().getMessage()).contains("Maman (22)");
    }

    @Test
    void onNeLitPasLaNotificationDUnAutre() {
        when(repository.findByIdNotificationAndUserId(1L, "u2")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.marquerLue("u2", 1L)).isInstanceOf(ResourceNotFoundException.class);
    }

    /** Le JSON déposé dans RabbitMQ doit redonner exactement le même événement à la lecture. */
    @Test
    void lesMessagesJsonSontRelusALIdentique() {
        MessageConverter converter = new RabbitConfig().messageConverter(JsonMapper.builder().findAndAddModules().build());
        for (Object event : List.of(demande("DEMANDE_CREEE"), sos(List.of()))) {
            assertThat(converter.fromMessage(converter.toMessage(event, new MessageProperties()))).isEqualTo(event);
        }
    }
}
