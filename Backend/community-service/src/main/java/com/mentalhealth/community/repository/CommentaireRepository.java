package com.mentalhealth.community.repository;

import com.mentalhealth.community.model.Commentaire;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CommentaireRepository extends MongoRepository<Commentaire, String> {

    List<Commentaire> findByPublicationIdOrderByDateCommentaireAsc(String publicationId);

    long countByPublicationId(String publicationId);

    void deleteByPublicationId(String publicationId);
}
