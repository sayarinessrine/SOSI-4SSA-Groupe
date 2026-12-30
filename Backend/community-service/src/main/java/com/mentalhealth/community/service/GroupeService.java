package com.mentalhealth.community.service;

import com.mentalhealth.community.dto.GroupeRequest;
import com.mentalhealth.community.dto.GroupeResponse;
import com.mentalhealth.community.exception.ConflitException;
import com.mentalhealth.community.model.*;
import com.mentalhealth.community.repository.GroupeRepository;
import com.mentalhealth.community.repository.MembreGroupeRepository;
import com.mentalhealth.community.security.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupeService {

    private final GroupeRepository groupeRepo;
    private final MembreGroupeRepository membreRepo;
    private final MembreService membreService;
    private final PublicationService publicationService;
    private final UtilisateurConnecte utilisateur;

    public List<GroupeResponse> list(Theme theme) {
        List<Groupe> groupes = theme == null
                ? groupeRepo.findAllByOrderByDateCreationDesc()
                : groupeRepo.findByThemeOrderByDateCreationDesc(theme);
        return groupes.stream().map(this::versReponse).toList();
    }

    public GroupeResponse get(String id) {
        return versReponse(membreService.groupe(id));
    }

    /** Le créateur devient automatiquement membre, avec le rôle ADMIN du groupe. */
    public GroupeResponse create(GroupeRequest req) {
        String nom = req.nom().trim();
        verifierNomLibre(nom);
        Groupe groupe = groupeRepo.save(Groupe.builder()
                .nom(nom).description(req.description()).theme(req.theme())
                .statut(StatutGroupe.ACTIF).createurId(utilisateur.id()).dateCreation(Instant.now())
                .build());
        membreService.ajouter(groupe.getId(), utilisateur.id(), RoleMembre.ADMIN);
        return versReponse(groupe);
    }

    public GroupeResponse update(String id, GroupeRequest req) {
        Groupe groupe = membreService.groupe(id);
        membreService.exigerAdminDuGroupe(id);
        String nom = req.nom().trim();
        if (!nom.equalsIgnoreCase(groupe.getNom())) {
            verifierNomLibre(nom);
        }
        groupe.setNom(nom);
        groupe.setDescription(req.description());
        groupe.setTheme(req.theme());
        return versReponse(groupeRepo.save(groupe));
    }

    /** Archiver ou réactiver un groupe. */
    public GroupeResponse changeStatut(String id, StatutGroupe statut) {
        Groupe groupe = membreService.groupe(id);
        membreService.exigerAdminDuGroupe(id);
        groupe.setStatut(statut);
        return versReponse(groupeRepo.save(groupe));
    }

    /**
     * Supprime aussi les publications et les membres du groupe.
     * Le groupe est supprimé en dernier : si la suppression s'arrête au milieu, on peut la relancer.
     */
    public void delete(String id) {
        membreService.groupe(id);
        membreService.exigerAdminDuGroupe(id);
        publicationService.deleteByGroupe(id);
        membreRepo.deleteByGroupeId(id);
        groupeRepo.deleteById(id);
    }

    GroupeResponse versReponse(Groupe g) {
        return GroupeResponse.de(g, membreRepo.countByGroupeId(g.getId()), membreService.monRole(g.getId()));
    }

    private void verifierNomLibre(String nom) {
        if (groupeRepo.existsByNomIgnoreCase(nom)) {
            throw new ConflitException("Un groupe porte déjà ce nom");
        }
    }
}
