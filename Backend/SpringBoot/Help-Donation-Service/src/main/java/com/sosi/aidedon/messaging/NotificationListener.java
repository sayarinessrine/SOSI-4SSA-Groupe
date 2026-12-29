package com.sosi.aidedon.messaging;

import com.sosi.aidedon.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Consommateur RabbitMQ : lit les files et crée les notifications, en arrière-plan.
 * La requête HTTP (SOS ou demande de don) est déjà terminée : l'utilisateur n'attend pas.
 * Si ce traitement est arrêté, les messages restent dans la file durable et sont lus au redémarrage.
 */
@Component
@ConditionalOnProperty(name = "sosi.messaging.enabled", havingValue = "true", matchIfMissing = true)
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    private final NotificationService service;

    public NotificationListener(NotificationService service) {
        this.service = service;
    }

    @RabbitListener(queues = RabbitConfig.DEMANDE_DON_QUEUE)
    public void demandeDon(DemandeDonEvent event) {
        int nb = service.notifierDonneurs(event);
        log.info("Message lu dans {} : demande {}, {} donneurs notifiés", RabbitConfig.DEMANDE_DON_QUEUE,
                event.idDemande(), nb);
    }

    @RabbitListener(queues = RabbitConfig.URGENCE_QUEUE)
    public void urgence(UrgenceEvent event) {
        service.notifierAuteurSos(event);
        log.info("Message lu dans {} : SOS {} ({})", RabbitConfig.URGENCE_QUEUE, event.idUrgence(), event.type());
    }
}
