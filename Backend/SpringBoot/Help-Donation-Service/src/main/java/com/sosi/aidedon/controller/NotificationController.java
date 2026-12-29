package com.sosi.aidedon.controller;

import com.sosi.aidedon.dto.NotificationResponse;
import com.sosi.aidedon.security.CurrentUser;
import com.sosi.aidedon.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aide-don/notifications")
@Tag(name = "Notifications", description = "Créées en arrière-plan à partir des messages RabbitMQ")
public class NotificationController {

    private final NotificationService service;
    private final CurrentUser currentUser;

    public NotificationController(NotificationService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping
    @Operation(summary = "Mes notifications, la plus récente d'abord")
    public List<NotificationResponse> mesNotifications() {
        return service.mesNotifications(currentUser.id());
    }

    @PatchMapping("/{id}/lue")
    @Operation(summary = "Marquer une de mes notifications comme lue")
    public NotificationResponse marquerLue(@PathVariable Long id) {
        return service.marquerLue(currentUser.id(), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une de mes notifications")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(currentUser.id(), id);
    }
}
