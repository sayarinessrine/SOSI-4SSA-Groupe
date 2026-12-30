package com.mentalhealth.community.controller;

import com.mentalhealth.community.config.ReglesCommunaute;
import com.mentalhealth.community.dto.*;
import com.mentalhealth.community.model.Theme;
import com.mentalhealth.community.service.GroupeService;
import com.mentalhealth.community.service.MembreService;
import com.mentalhealth.community.service.PublicationService;
import com.mentalhealth.community.service.RecommandationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/** Le contrôleur reçoit la requête et choisit le code HTTP. Les règles métier sont dans les services. */
@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
@Tag(name = "1. Groupes", description = "Groupes de soutien et adhésions")
@ApiResponse(responseCode = "401", description = "Jeton absent, expiré ou invalide")
public class GroupeController {

    private final GroupeService groupeService;
    private final MembreService membreService;
    private final PublicationService publicationService;
    private final RecommandationService recommandationService;
    private final ReglesCommunaute regles;

    @GetMapping
    @Operation(summary = "Lister les groupes", description = "Filtre facultatif par thème")
    @ApiResponse(responseCode = "200", description = "Liste des groupes")
    @ApiResponse(responseCode = "400", description = "Thème inconnu")
    public List<GroupeResponse> list(@RequestParam(required = false) Theme theme) {
        return groupeService.list(theme);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Voir un groupe")
    @ApiResponse(responseCode = "200", description = "Groupe trouvé")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    public GroupeResponse get(@PathVariable String id) {
        return groupeService.get(id);
    }

    @PostMapping
    @Operation(summary = "Créer un groupe", description = "Le créateur en devient membre, avec le rôle ADMIN du groupe")
    @ApiResponse(responseCode = "201", description = "Groupe créé")
    @ApiResponse(responseCode = "400", description = "Nom ou thème manquant, ou texte trop long")
    @ApiResponse(responseCode = "409", description = "Un groupe porte déjà ce nom")
    public ResponseEntity<GroupeResponse> create(@Valid @RequestBody GroupeRequest req) {
        GroupeResponse cree = groupeService.create(req);
        return ResponseEntity.created(URI.create("/api/groups/" + cree.id())).body(cree);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un groupe", description = "Réservé à un administrateur du groupe")
    @ApiResponse(responseCode = "200", description = "Groupe modifié")
    @ApiResponse(responseCode = "400", description = "Nom ou thème manquant, ou texte trop long")
    @ApiResponse(responseCode = "403", description = "Pas administrateur du groupe")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    @ApiResponse(responseCode = "409", description = "Un groupe porte déjà ce nom")
    public GroupeResponse update(@PathVariable String id, @Valid @RequestBody GroupeRequest req) {
        return groupeService.update(id, req);
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Archiver ou réactiver un groupe", description = "Un groupe archivé est en lecture seule")
    @ApiResponse(responseCode = "200", description = "Statut modifié")
    @ApiResponse(responseCode = "400", description = "Statut inconnu")
    @ApiResponse(responseCode = "403", description = "Pas administrateur du groupe")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    public GroupeResponse changeStatut(@PathVariable String id, @Valid @RequestBody StatutGroupeRequest req) {
        return groupeService.changeStatut(id, req.statut());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un groupe", description = "Supprime aussi ses membres et ses publications")
    @ApiResponse(responseCode = "204", description = "Groupe supprimé")
    @ApiResponse(responseCode = "403", description = "Pas administrateur du groupe")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    public void delete(@PathVariable String id) {
        groupeService.delete(id);
    }

    // ---- Membres ----

    @PostMapping("/{id}/join")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Rejoindre un groupe")
    @ApiResponse(responseCode = "201", description = "Vous êtes membre du groupe")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    @ApiResponse(responseCode = "409", description = "Déjà membre, ou groupe archivé")
    public MembreResponse join(@PathVariable String id) {
        return membreService.join(id);
    }

    @GetMapping("/{id}/members")
    @Operation(summary = "Lister les membres d'un groupe", description = "Réservé aux membres : l'appartenance à un groupe est confidentielle")
    @ApiResponse(responseCode = "200", description = "Liste des membres")
    @ApiResponse(responseCode = "403", description = "Pas membre du groupe")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    public List<MembreResponse> members(@PathVariable String id) {
        return membreService.members(id);
    }

    @DeleteMapping("/{id}/members/{utilisateurId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Quitter un groupe ou exclure un membre", description = "Exclure quelqu'un d'autre est réservé à un administrateur du groupe")
    @ApiResponse(responseCode = "204", description = "Membre retiré")
    @ApiResponse(responseCode = "403", description = "Pas administrateur du groupe")
    @ApiResponse(responseCode = "404", description = "Groupe ou membre introuvable")
    @ApiResponse(responseCode = "409", description = "Le créateur ne peut pas quitter son groupe")
    public void removeMember(@PathVariable String id, @PathVariable String utilisateurId) {
        membreService.remove(id, utilisateurId);
    }

    // ---- Publications du groupe, conseils et règles ----

    @GetMapping("/{id}/posts")
    @Operation(summary = "Lister les publications d'un groupe", description = "Réservé aux membres : les échanges sont confidentiels")
    @ApiResponse(responseCode = "200", description = "Publications, la plus récente en premier")
    @ApiResponse(responseCode = "403", description = "Pas membre du groupe")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    public List<PublicationResponse> posts(@PathVariable String id) {
        return publicationService.byGroupe(id);
    }

    @GetMapping("/recommandes")
    @Operation(summary = "Groupes conseillés pour moi", description = "Selon ma dernière analyse du service Bien-être (OpenFeign). "
            + "Si ce service est arrêté, renvoie les groupes les plus populaires.")
    @ApiResponse(responseCode = "200", description = "Conseil personnalisé ou repli")
    public RecommandationResponse recommandes() {
        return recommandationService.pourMoi();
    }

    @GetMapping("/regles")
    @Operation(summary = "Règles de la communauté", description = "Valeurs fournies par le Config Server")
    @ApiResponse(responseCode = "200", description = "Règles en vigueur")
    public ReglesResponse regles() {
        return new ReglesResponse(regles.getMessageBienvenue(), regles.getSeuilSignalements(), regles.getMotsInterdits());
    }
}
