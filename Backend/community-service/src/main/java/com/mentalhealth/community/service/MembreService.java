package com.mentalhealth.community.service;

import com.mentalhealth.community.dto.MembreResponse;
import com.mentalhealth.community.exception.AccesRefuseException;
import com.mentalhealth.community.exception.ConflitException;
import com.mentalhealth.community.exception.NotFoundException;
import com.mentalhealth.community.model.*;
import com.mentalhealth.community.repository.GroupeRepository;
import com.mentalhealth.community.repository.MembreGroupeRepository;
import com.mentalhealth.community.security.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/** Adhésions et droits dans un groupe. Les autres services l'utilisent pour vérifier qui a le droit de faire quoi. */
@Service
@RequiredArgsConstructor
public class MembreService {

    private final GroupeRepository groupeRepo;
    private final MembreGroupeRepository membreRepo;
    private final UtilisateurConnecte utilisateur;

    public MembreResponse join(String groupeId) {
        exigerActif(groupe(groupeId));
        if (estMembre(groupeId)) {
            throw new ConflitException("Vous êtes déjà membre de ce groupe");
        }
        return MembreResponse.de(ajouter(groupeId, utilisateur.id(), RoleMembre.MEMBRE));
    }

    public List<MembreResponse> members(String groupeId) {
        groupe(groupeId);
        exigerLecture(groupeId);
        return membreRepo.findByGroupeIdOrderByDateAdhesionAsc(groupeId).stream().map(MembreResponse::de).toList();
    }

    /** Quitter le groupe (soi-même) ou exclure quelqu'un (administrateur du groupe). */
    public void remove(String groupeId, String utilisateurId) {
        Groupe groupe = groupe(groupeId);
        if (!utilisateurId.equals(utilisateur.id())) {
            exigerAdminDuGroupe(groupeId);
        }
        if (utilisateurId.equals(groupe.getCreateurId())) {
            throw new ConflitException("Le créateur ne peut pas quitter son groupe : il peut l'archiver ou le supprimer");
        }
        MembreGroupe membre = membreRepo.findByGroupeIdAndUtilisateurId(groupeId, utilisateurId)
                .orElseThrow(() -> new NotFoundException(utilisateurId + " n'est pas membre de ce groupe"));
        membreRepo.delete(membre);
    }

    // ---- Méthodes utilisées par les autres services ----

    MembreGroupe ajouter(String groupeId, String utilisateurId, RoleMembre role) {
        return membreRepo.save(MembreGroupe.builder()
                .groupeId(groupeId).utilisateurId(utilisateurId).role(role).dateAdhesion(Instant.now())
                .build());
    }

    Groupe groupe(String id) {
        return groupeRepo.findById(id).orElseThrow(() -> new NotFoundException("Groupe introuvable : " + id));
    }

    boolean estMembre(String groupeId) {
        return membreRepo.existsByGroupeIdAndUtilisateurId(groupeId, utilisateur.id());
    }

    /** Mon rôle dans le groupe, ou null si je n'en suis pas membre. */
    RoleMembre monRole(String groupeId) {
        return membreRepo.findByGroupeIdAndUtilisateurId(groupeId, utilisateur.id()).map(MembreGroupe::getRole).orElse(null);
    }

    /** Administrateur du groupe, ou administrateur de la plateforme (rôle Keycloak admin). */
    boolean peutAdministrer(String groupeId) {
        return utilisateur.estAdmin() || monRole(groupeId) == RoleMembre.ADMIN;
    }

    /** Confidentialité : seuls les membres (et l'administrateur de la plateforme) voient les membres et les publications. */
    void exigerLecture(String groupeId) {
        if (!utilisateur.estAdmin() && !estMembre(groupeId)) {
            throw new AccesRefuseException("Rejoignez le groupe pour voir ses membres et ses publications");
        }
    }

    void exigerAdminDuGroupe(String groupeId) {
        if (!peutAdministrer(groupeId)) {
            throw new AccesRefuseException("Seul un administrateur du groupe peut faire cette action");
        }
    }

    void exigerMembre(String groupeId) {
        if (!estMembre(groupeId)) {
            throw new AccesRefuseException("Rejoignez le groupe pour participer");
        }
    }

    void exigerActif(Groupe groupe) {
        if (groupe.getStatut() == StatutGroupe.ARCHIVE) {
            throw new ConflitException("Ce groupe est archivé : il est en lecture seule");
        }
    }
}
