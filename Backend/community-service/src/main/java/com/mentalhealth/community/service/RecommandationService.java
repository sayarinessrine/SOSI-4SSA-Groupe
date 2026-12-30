package com.mentalhealth.community.service;

import com.mentalhealth.community.client.AnalyseStress;
import com.mentalhealth.community.client.BienEtreClient;
import com.mentalhealth.community.dto.GroupeResponse;
import com.mentalhealth.community.dto.RecommandationResponse;
import com.mentalhealth.community.model.StatutGroupe;
import com.mentalhealth.community.model.Theme;
import com.mentalhealth.community.repository.GroupeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Conseille des groupes selon la dernière analyse de stress (service Bien-être, appelé avec OpenFeign).
 * Si ce service est arrêté, ou s'il n'y a pas encore d'analyse, on propose les groupes les plus populaires.
 */
@Service
@RequiredArgsConstructor
public class RecommandationService {

    private static final int MAXIMUM = 5;

    private final BienEtreClient bienEtreClient;
    private final GroupeRepository groupeRepo;
    private final GroupeService groupeService;

    public RecommandationResponse pourMoi() {
        AnalyseStress analyse = bienEtreClient.maDerniereAnalyse();

        if (analyse.serviceIndisponible()) {
            return new RecommandationResponse(false,
                    "Le service Bien-être est indisponible : voici les groupes les plus populaires.",
                    groupesARejoindre(null));
        }
        if (analyse.predictedStressType() == null) {
            return new RecommandationResponse(false,
                    "Remplissez le questionnaire Bien-être pour un conseil personnalisé. En attendant, voici les groupes les plus populaires.",
                    groupesARejoindre(null));
        }
        if ("DISTRESS".equals(analyse.predictedStressType())) {
            return new RecommandationResponse(true,
                    "Votre dernière analyse indique un stress négatif : ces groupes peuvent vous aider.",
                    groupesARejoindre(Theme.STRESS_ANXIETE));
        }
        return new RecommandationResponse(true,
                "Votre dernière analyse est rassurante : ces groupes vous aident à garder l'équilibre.",
                groupesARejoindre(Theme.BIEN_ETRE));
    }

    /** Groupes actifs dont je ne suis pas encore membre, du plus populaire au moins populaire. theme null : tous les thèmes. */
    private List<GroupeResponse> groupesARejoindre(Theme theme) {
        return groupeRepo.findByStatut(StatutGroupe.ACTIF).stream()
                .filter(g -> theme == null || g.getTheme() == theme)
                .map(groupeService::versReponse)
                .filter(g -> g.monRole() == null)
                .sorted(Comparator.comparingLong(GroupeResponse::nombreMembres).reversed())
                .limit(MAXIMUM)
                .toList();
    }
}
