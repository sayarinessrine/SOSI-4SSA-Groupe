package com.sosi.aidedon.dto;

import com.sosi.aidedon.entity.Notification;

import java.time.LocalDateTime;

public record NotificationResponse(Long idNotification, String titre, String message, boolean lue,
                                   LocalDateTime dateCreation) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getIdNotification(), n.getTitre(), n.getMessage(), n.isLue(),
                n.getDateCreation());
    }
}
