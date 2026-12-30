package com.mentalhealth.community.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.TreeMap;

/**
 * Transforme toutes les erreurs en Problem Details (RFC 9457) avec le bon code HTTP.
 * La classe parente gère déjà les erreurs de Spring MVC (405, 415, paramètre manquant, route inconnue...).
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // ---- Erreurs métier ----

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail introuvable(NotFoundException e) {
        return probleme(HttpStatus.NOT_FOUND, "Ressource introuvable", e.getMessage());
    }

    @ExceptionHandler(AccesRefuseException.class)
    public ProblemDetail refuse(AccesRefuseException e) {
        return probleme(HttpStatus.FORBIDDEN, "Action refusée", e.getMessage());
    }

    @ExceptionHandler(ConflitException.class)
    public ProblemDetail conflit(ConflitException e) {
        return probleme(HttpStatus.CONFLICT, "Action impossible", e.getMessage());
    }

    @ExceptionHandler(ContenuRefuseException.class)
    public ProblemDetail contenuRefuse(ContenuRefuseException e) {
        return probleme(HttpStatus.UNPROCESSABLE_ENTITY, "Contenu refusé", e.getMessage());
    }

    /** Deux requêtes identiques en même temps : c'est l'index unique de MongoDB qui bloque la seconde. */
    @ExceptionHandler(DuplicateKeyException.class)
    public ProblemDetail doublon(DuplicateKeyException e) {
        return probleme(HttpStatus.CONFLICT, "Action impossible", "Cet élément existe déjà");
    }

    // ---- Sécurité (erreurs transmises par SecurityConfig) ----

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail nonAuthentifie(AuthenticationException e) {
        return probleme(HttpStatus.UNAUTHORIZED, "Non authentifié", "Jeton absent, expiré ou invalide");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail mauvaisRole(AccessDeniedException e) {
        return probleme(HttpStatus.FORBIDDEN, "Accès refusé", "Votre rôle ne permet pas cette action");
    }

    // ---- Requêtes invalides ----

    /** @Valid a échoué : on renvoie la liste des champs en erreur. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        Map<String, String> erreurs = new TreeMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> erreurs.putIfAbsent(f.getField(), f.getDefaultMessage()));
        ProblemDetail corps = probleme(HttpStatus.BAD_REQUEST, "Données invalides", String.join(" ; ", erreurs.values()));
        corps.setProperty("erreurs", erreurs);
        return handleExceptionInternal(e, corps, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        ProblemDetail corps = probleme(HttpStatus.BAD_REQUEST, "Requête mal formée",
                "Le corps JSON est absent, illisible ou contient une valeur non autorisée");
        return handleExceptionInternal(e, corps, headers, status, request);
    }

    /** Erreur imprévue : le détail va dans les logs, jamais dans la réponse. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail imprevue(Exception e) {
        log.error("Erreur imprévue", e);
        return probleme(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne", "Une erreur inattendue est survenue");
    }

    private static ProblemDetail probleme(HttpStatus status, String titre, String detail) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detail);
        p.setTitle(titre);
        return p;
    }
}
