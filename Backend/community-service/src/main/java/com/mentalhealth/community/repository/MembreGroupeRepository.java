package com.mentalhealth.community.repository;
import com.mentalhealth.community.model.MembreGroupe;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface MembreGroupeRepository extends MongoRepository<MembreGroupe, String> {
    java.util.List<MembreGroupe> findByGroupeId(String groupeId);
    boolean existsByGroupeIdAndUtilisateurId(String groupeId, String utilisateurId);
}
