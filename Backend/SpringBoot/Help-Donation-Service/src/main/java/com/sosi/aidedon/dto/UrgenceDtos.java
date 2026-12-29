package com.sosi.aidedon.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sosi.aidedon.client.HopitalDto;
import com.sosi.aidedon.entity.Urgence;
import com.sosi.aidedon.entity.enums.StatutUrgence;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class UrgenceDtos {

    private UrgenceDtos() {
    }

    /** Déclenchement d'une alerte SOS. La date et l'heure sont fixées par le serveur. */
    @Schema(example = """
            {"message": "Chute, besoin d'aide", "latitude": 36.8065, "longitude": 10.1815}""")
    public record UrgenceRequest(
            @Size(max = 500) String message,
            @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
            @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude
    ) {
    }

    @Schema(example = """
            {"statut": "EN_COURS"}""")
    public record ChangementStatutRequest(@NotNull StatutUrgence statut) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record UrgenceResponse(
            Long idUrgence,
            String userId,
            String nomUtilisateur,
            LocalDate dateUrgence,
            LocalTime heureUrgence,
            String message,
            Double latitude,
            Double longitude,
            StatutUrgence statut,
            @Schema(description = "Nombre de contacts d'urgence transmis dans RabbitMQ (seulement au déclenchement)")
            Integer contactsPrevenus,
            @Schema(description = "Hôpitaux avec un service d'urgence, ou le SAMU si le service Médical est arrêté (seulement au déclenchement)")
            List<HopitalDto> hopitaux
    ) {
        public static UrgenceResponse from(Urgence u, Integer contactsPrevenus, List<HopitalDto> hopitaux) {
            return new UrgenceResponse(u.getIdUrgence(), u.getUserId(), u.getNomUtilisateur(), u.getDateUrgence(), u.getHeureUrgence(),
                    u.getMessage(), u.getLatitude(), u.getLongitude(), u.getStatut(), contactsPrevenus, hopitaux);
        }

        public static UrgenceResponse from(Urgence u) {
            return from(u, null, null);
        }
    }
}
