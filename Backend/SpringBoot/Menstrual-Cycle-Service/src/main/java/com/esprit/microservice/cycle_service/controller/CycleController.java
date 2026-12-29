package com.esprit.microservice.cycle_service.controller;

import com.esprit.microservice.cycle_service.entity.Cycle;
import com.esprit.microservice.cycle_service.entity.PredictionCycle;
import com.esprit.microservice.cycle_service.service.CycleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Cycles", description = "Cycles menstruels et prédictions")
@RequestMapping("/api/cycles")
public class CycleController {

    private final CycleService service;

    public CycleController(CycleService service) { this.service = service; }

    @Operation(summary = "Lister les cycles (filtre utilisatriceId)")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Succès"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide")})
    @GetMapping
    public List<Cycle> all(@RequestParam(required = false) Long utilisatriceId) {
        return utilisatriceId == null ? service.findAll() : service.findByUtilisatrice(utilisatriceId);
    }

    @Operation(summary = "Détail d'un cycle")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Succès"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide"), @ApiResponse(responseCode = "404", description = "Introuvable")})
    @GetMapping("/{id}")
    public Cycle get(@PathVariable Long id) { return service.findById(id); }

    @Operation(summary = "Créer un cycle")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Cycle créé"), @ApiResponse(responseCode = "400", description = "Données invalides (Problem Details)"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant (admin requis)")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cycle create(@Valid @RequestBody Cycle cycle) { return service.create(cycle); }

    @Operation(summary = "Modifier un cycle")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Succès"), @ApiResponse(responseCode = "400", description = "Données invalides (Problem Details)"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant (admin requis)"), @ApiResponse(responseCode = "404", description = "Introuvable")})
    @PutMapping("/{id}")
    public Cycle update(@PathVariable Long id, @Valid @RequestBody Cycle cycle) {
        return service.update(id, cycle);
    }

    @Operation(summary = "Supprimer un cycle")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Supprimé"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant (admin requis)"), @ApiResponse(responseCode = "404", description = "Introuvable")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }

    @Operation(summary = "Calculer la prédiction (publie un message RabbitMQ)")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Prédiction calculée"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant (admin requis)"), @ApiResponse(responseCode = "404", description = "Introuvable")})
    @PostMapping("/{id}/prediction")
    @ResponseStatus(HttpStatus.CREATED)
    public PredictionCycle predire(@PathVariable Long id) { return service.calculerPrediction(id); }

    @Operation(summary = "Dernière prédiction d'un cycle")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Succès"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide"), @ApiResponse(responseCode = "404", description = "Introuvable")})
    @GetMapping("/{id}/prediction")
    public PredictionCycle prediction(@PathVariable Long id) { return service.dernierePrediction(id); }
}