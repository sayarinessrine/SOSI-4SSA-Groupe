package com.esprit.microservice.cycle_service.controller;

import com.esprit.microservice.cycle_service.entity.Symptome;
import com.esprit.microservice.cycle_service.service.SymptomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Symptômes", description = "Symptômes d'un cycle ; une intensité élevée envoie une alerte RabbitMQ")
@RequestMapping("/api/symptomes")
public class SymptomeController {

    private final SymptomeService service;

    public SymptomeController(SymptomeService service) { this.service = service; }

    @Operation(summary = "Lister les symptômes (filtre cycleId)")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Succès"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide")})
    @GetMapping
    public List<Symptome> all(@RequestParam(required = false) Long cycleId) {
        return cycleId == null ? service.findAll() : service.findByCycle(cycleId);
    }

    @Operation(summary = "Détail d'un symptôme")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Succès"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide"), @ApiResponse(responseCode = "404", description = "Introuvable")})
    @GetMapping("/{id}")
    public Symptome get(@PathVariable Long id) { return service.findById(id); }

    @Operation(summary = "Créer un symptôme")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Symptôme créé"), @ApiResponse(responseCode = "400", description = "Données invalides (Problem Details)"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant (admin requis)"), @ApiResponse(responseCode = "404", description = "Introuvable")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Symptome create(@Valid @RequestBody Symptome symptome) { return service.create(symptome); }

    @Operation(summary = "Modifier un symptôme")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Succès"), @ApiResponse(responseCode = "400", description = "Données invalides (Problem Details)"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant (admin requis)"), @ApiResponse(responseCode = "404", description = "Introuvable")})
    @PutMapping("/{id}")
    public Symptome update(@PathVariable Long id, @Valid @RequestBody Symptome symptome) { return service.update(id, symptome); }

    @Operation(summary = "Supprimer un symptôme")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Supprimé"), @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant (admin requis)"), @ApiResponse(responseCode = "404", description = "Introuvable")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}