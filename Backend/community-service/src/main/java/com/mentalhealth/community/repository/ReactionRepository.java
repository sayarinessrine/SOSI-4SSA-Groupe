package com.mentalhealth.community.repository;
import com.mentalhealth.community.model.Reaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface ReactionRepository extends MongoRepository<Reaction, String> {
    java.util.List<Reaction> findByPublicationId(String publicationId);
}
