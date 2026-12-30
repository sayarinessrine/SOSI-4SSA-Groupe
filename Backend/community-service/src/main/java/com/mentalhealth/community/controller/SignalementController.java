package com.mentalhealth.community.controller;

import com.mentalhealth.community.dto.DecisionRequest;
import com.mentalhealth.community.dto.SignalementRequest;
import com.mentalhealth.community.dto.SignalementResponse;
import com.mentalhealth.community.model.StatutSignalement;
import com.mentalhealth.community.service.SignalementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Les rôles de ces routes sont définis dans SecurityConfig (et dans la Gateway). */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "3. Signalements", description = "Signaler une publication (tous) et modérer (rôle admin)")
@ApiResponse(responseCode = "401", description = "Jeton absent, expiré ou invalide")
public class SignalementController {

    private final SignalementService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Signaler une publication", description = "Au-delà du seuil fixé dans le Config Server, la publication est masquée")
    @ApiResponse(responseCode = "201", description = "Signalement enregistré")
    @ApiResponse(responseCode = "400", description = "Publication ou motif manquant")
    @ApiResponse(responseCode = "403", description = "Pas membre du groupe")
    @ApiResponse(responseCode = "404", description = "Publication introuvable")
    @ApiResponse(responseCode = "409", description = "Déjà signalée, ou c'est votre propre publication")
    public SignalementResponse create(@Valid @RequestBody SignalementRequest req) {
        return service.create(req);
    }

    @GetMapping
    @Operation(summary = "Lister les signalements (admin)", description = "Filtre facultatif par statut")
    @ApiResponse(responseCode = "200", description = "Liste des signalements")
    @ApiResponse(responseCode = "400", description = "Statut inconnu")
    @ApiResponse(responseCode = "403", description = "Rôle admin nécessaire")
    public List<SignalementResponse> list(@RequestParam(required = false) StatutSignalement statut) {
        return service.list(statut);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Traiter un signalement (admin)", description = "Accepté : la publication reste masquée. Rejeté : elle redevient visible.")
    @ApiResponse(responseCode = "200", description = "Décision enregistrée")
    @ApiResponse(responseCode = "400", description = "Décision absente")
    @ApiResponse(responseCode = "403", description = "Rôle admin nécessaire")
    @ApiResponse(responseCode = "404", description = "Signalement introuvable")
    @ApiResponse(responseCode = "409", description = "Signalement déjà traité")
    public SignalementResponse decide(@PathVariable String id, @Valid @RequestBody DecisionRequest req) {
        return service.decide(id, req.accepte());
    }
}
