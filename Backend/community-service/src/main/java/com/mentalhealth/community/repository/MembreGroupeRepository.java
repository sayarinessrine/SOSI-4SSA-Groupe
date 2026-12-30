package com.mentalhealth.community.repository;

import com.mentalhealth.community.model.MembreGroupe;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface MembreGroupeRepository extends MongoRepository<MembreGroupe, String> {

    List<MembreGroupe> findByGroupeIdOrderByDateAdhesionAsc(String groupeId);

    Optional<MembreGroupe> findByGroupeIdAndUtilisateurId(String groupeId, String utilisateurId);

    boolean existsByGroupeIdAndUtilisateurId(String groupeId, String utilisateurId);

    long countByGroupeId(String groupeId);

    void deleteByGroupeId(String groupeId);
}
