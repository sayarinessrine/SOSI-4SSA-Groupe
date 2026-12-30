package com.mentalhealth.community.config;

import com.mentalhealth.community.model.*;
import com.mentalhealth.community.repository.GroupeRepository;
import com.mentalhealth.community.repository.MembreGroupeRepository;
import com.mentalhealth.community.repository.PublicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;

/** Quelques groupes au premier démarrage (base vide), pour la démonstration. Désactivable : community.demo-data=false. */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "community.demo-data", havingValue = "true")
public class DonneesDemo implements CommandLineRunner {

    private static final String CREATEUR = "admin1"; // compte de test du realm Keycloak

    private final GroupeRepository groupeRepo;
    private final MembreGroupeRepository membreRepo;
    private final PublicationRepository publicationRepo;

    @Override
    public void run(String... args) {
        if (groupeRepo.count() > 0) {
            return;
        }
        Groupe stress = groupe("Vivre avec le stress", "Partager ses difficultés et ses solutions au quotidien", Theme.STRESS_ANXIETE);
        groupe("Prendre soin de soi", "Sommeil, activité physique, détente : nos bonnes habitudes", Theme.BIEN_ETRE);
        groupe("Futures et jeunes mamans", "Entraide pendant la grossesse et après la naissance", Theme.MATERNITE);

        publicationRepo.save(Publication.builder()
                .groupeId(stress.getId()).auteurId(CREATEUR)
                .titre("Bienvenue !").contenu("Présentez-vous si vous le souhaitez. Ici, on écoute sans juger.")
                .statut(StatutPublication.VISIBLE).datePublication(Instant.now())
                .build());
        log.info("Données de démonstration ajoutées : 3 groupes");
    }

    private Groupe groupe(String nom, String description, Theme theme) {
        Groupe g = groupeRepo.save(Groupe.builder()
                .nom(nom).description(description).theme(theme).statut(StatutGroupe.ACTIF)
                .createurId(CREATEUR).dateCreation(Instant.now())
                .build());
        membreRepo.save(MembreGroupe.builder()
                .groupeId(g.getId()).utilisateurId(CREATEUR).role(RoleMembre.ADMIN).dateAdhesion(Instant.now())
                .build());
        return g;
    }
}
