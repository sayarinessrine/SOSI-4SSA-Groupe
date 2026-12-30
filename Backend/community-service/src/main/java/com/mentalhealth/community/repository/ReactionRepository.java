package com.mentalhealth.community.repository;

import com.mentalhealth.community.model.Reaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ReactionRepository extends MongoRepository<Reaction, String> {

    List<Reaction> findByPublicationId(String publicationId);

    Optional<Reaction> findByPublicationIdAndUtilisateurId(String publicationId, String utilisateurId);

    void deleteByPublicationId(String publicationId);
}
