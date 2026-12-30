package com.mentalhealth.community.repository;

import com.mentalhealth.community.model.Groupe;
import com.mentalhealth.community.model.StatutGroupe;
import com.mentalhealth.community.model.Theme;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

/** Spring Data écrit la requête MongoDB à partir du nom de la méthode. */
public interface GroupeRepository extends MongoRepository<Groupe, String> {

    List<Groupe> findAllByOrderByDateCreationDesc();

    List<Groupe> findByThemeOrderByDateCreationDesc(Theme theme);

    List<Groupe> findByStatut(StatutGroupe statut);

    boolean existsByNomIgnoreCase(String nom);
}
