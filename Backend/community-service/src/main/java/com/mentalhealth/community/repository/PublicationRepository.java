package com.mentalhealth.community.repository;
import com.mentalhealth.community.model.Publication;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface PublicationRepository extends MongoRepository<Publication, String> {
    java.util.List<Publication> findByGroupeId(String groupeId);
}
