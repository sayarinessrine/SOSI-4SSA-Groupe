package com.mentalhealth.community.controller;

import com.mentalhealth.community.dto.*;
import com.mentalhealth.community.service.PublicationService;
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

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Tag(name = "2. Publications", description = "Publications, commentaires et réactions (réservés aux membres du groupe)")
@ApiResponse(responseCode = "401", description = "Jeton absent, expiré ou invalide")
public class PublicationController {

    private final PublicationService service;

    @PostMapping
    @Operation(summary = "Publier dans un groupe")
    @ApiResponse(responseCode = "201", description = "Publication créée")
    @ApiResponse(responseCode = "400", description = "Titre ou contenu manquant, ou trop long")
    @ApiResponse(responseCode = "403", description = "Pas membre du groupe")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    @ApiResponse(responseCode = "409", description = "Groupe archivé")
    @ApiResponse(responseCode = "422", description = "Mot contraire à la charte")
    public ResponseEntity<PublicationResponse> create(@Valid @RequestBody PublicationRequest req) {
        PublicationResponse creee = service.create(req);
        return ResponseEntity.created(URI.create("/api/posts/" + creee.id())).body(creee);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Voir une publication")
    @ApiResponse(responseCode = "200", description = "Publication trouvée")
    @ApiResponse(responseCode = "403", description = "Pas membre du groupe")
    @ApiResponse(responseCode = "404", description = "Publication introuvable")
    public PublicationResponse get(@PathVariable String id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier ma publication")
    @ApiResponse(responseCode = "200", description = "Publication modifiée")
    @ApiResponse(responseCode = "400", description = "Titre ou contenu manquant, ou trop long")
    @ApiResponse(responseCode = "403", description = "Pas l'auteur de la publication")
    @ApiResponse(responseCode = "404", description = "Publication introuvable")
    @ApiResponse(responseCode = "409", description = "Groupe archivé")
    @ApiResponse(responseCode = "422", description = "Mot contraire à la charte")
    public PublicationResponse update(@PathVariable String id, @Valid @RequestBody PublicationUpdateRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une publication", description = "Auteur ou administrateur du groupe")
    @ApiResponse(responseCode = "204", description = "Publication supprimée")
    @ApiResponse(responseCode = "403", description = "Ni auteur, ni administrateur du groupe")
    @ApiResponse(responseCode = "404", description = "Publication introuvable")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }

    // ---- Commentaires ----

    @GetMapping("/{id}/comments")
    @Operation(summary = "Lister les commentaires")
    @ApiResponse(responseCode = "200", description = "Commentaires, le plus ancien en premier")
    @ApiResponse(responseCode = "403", description = "Pas membre du groupe")
    @ApiResponse(responseCode = "404", description = "Publication introuvable")
    public List<CommentaireResponse> comments(@PathVariable String id) {
        return service.comments(id);
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Commenter une publication")
    @ApiResponse(responseCode = "201", description = "Commentaire ajouté")
    @ApiResponse(responseCode = "400", description = "Commentaire vide, ou trop long")
    @ApiResponse(responseCode = "403", description = "Pas membre du groupe")
    @ApiResponse(responseCode = "404", description = "Publication introuvable")
    @ApiResponse(responseCode = "409", description = "Groupe archivé")
    @ApiResponse(responseCode = "422", description = "Mot contraire à la charte")
    public CommentaireResponse addComment(@PathVariable String id, @Valid @RequestBody CommentaireRequest req) {
        return service.addComment(id, req);
    }

    @DeleteMapping("/{id}/comments/{commentaireId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un commentaire", description = "Auteur ou administrateur du groupe")
    @ApiResponse(responseCode = "204", description = "Commentaire supprimé")
    @ApiResponse(responseCode = "403", description = "Ni auteur, ni administrateur du groupe")
    @ApiResponse(responseCode = "404", description = "Publication ou commentaire introuvable")
    public void deleteComment(@PathVariable String id, @PathVariable String commentaireId) {
        service.deleteComment(id, commentaireId);
    }

    // ---- Réactions ----

    @GetMapping("/{id}/reactions")
    @Operation(summary = "Lister les réactions")
    @ApiResponse(responseCode = "200", description = "Réactions de la publication")
    @ApiResponse(responseCode = "403", description = "Pas membre du groupe")
    @ApiResponse(responseCode = "404", description = "Publication introuvable")
    public List<ReactionResponse> reactions(@PathVariable String id) {
        return service.reactions(id);
    }

    @PutMapping("/{id}/reactions")
    @Operation(summary = "Réagir", description = "Une seule réaction par personne : la nouvelle remplace l'ancienne")
    @ApiResponse(responseCode = "200", description = "Réaction enregistrée")
    @ApiResponse(responseCode = "400", description = "Type inconnu (SOUTIEN, MERCI, COURAGE)")
    @ApiResponse(responseCode = "403", description = "Pas membre du groupe")
    @ApiResponse(responseCode = "404", description = "Publication introuvable")
    @ApiResponse(responseCode = "409", description = "Groupe archivé")
    public ReactionResponse react(@PathVariable String id, @Valid @RequestBody ReactionRequest req) {
        return service.react(id, req.type());
    }

    @DeleteMapping("/{id}/reactions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirer ma réaction")
    @ApiResponse(responseCode = "204", description = "Réaction retirée")
    @ApiResponse(responseCode = "403", description = "Pas membre du groupe")
    @ApiResponse(responseCode = "404", description = "Publication introuvable, ou aucune réaction à retirer")
    public void removeReaction(@PathVariable String id) {
        service.removeReaction(id);
    }
}
