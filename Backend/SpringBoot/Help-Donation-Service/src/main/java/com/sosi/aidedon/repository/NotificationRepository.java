package com.sosi.aidedon.repository;

import com.sosi.aidedon.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdOrderByDateCreationDesc(String userId);

    Optional<Notification> findByIdNotificationAndUserId(Long idNotification, String userId);
}
