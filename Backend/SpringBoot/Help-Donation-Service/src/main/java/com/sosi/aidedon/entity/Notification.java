package com.sosi.aidedon.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Notification affichée à un utilisateur, créée quand un message RabbitMQ est lu. */
@Entity
@Table(name = "notification", indexes = @Index(name = "idx_notification_user", columnList = "user_id"))
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notification")
    private Long idNotification;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(nullable = false)
    private boolean lue = false;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    public Notification() {
    }

    public Notification(String userId, String titre, String message) {
        this.userId = userId;
        this.titre = titre;
        this.message = message;
        this.dateCreation = LocalDateTime.now();
    }

    public Long getIdNotification() {
        return idNotification;
    }

    public void setIdNotification(Long idNotification) {
        this.idNotification = idNotification;
    }

    public String getUserId() {
        return userId;
    }

    public String getTitre() {
        return titre;
    }

    public String getMessage() {
        return message;
    }

    public boolean isLue() {
        return lue;
    }

    public void setLue(boolean lue) {
        this.lue = lue;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
}
