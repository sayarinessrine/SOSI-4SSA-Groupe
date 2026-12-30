package com.mentalhealth.community.repository;

import com.mentalhealth.community.model.Publication;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PublicationRepository extends MongoRepository<Publication, String> {

    List<Publication> findByGroupeIdOrderByDatePublicationDesc(String groupeId);
}
