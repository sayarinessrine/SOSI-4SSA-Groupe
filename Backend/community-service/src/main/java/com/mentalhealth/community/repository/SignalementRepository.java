package com.mentalhealth.community.repository;
import com.mentalhealth.community.model.Signalement;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface SignalementRepository extends MongoRepository<Signalement, String> {
}
