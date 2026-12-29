package com.mentalhealth.community.repository;
import com.mentalhealth.community.model.Commentaire;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface CommentaireRepository extends MongoRepository<Commentaire, String> {
    java.util.List<Commentaire> findByPublicationId(String publicationId);
}
