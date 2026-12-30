package com.mentalhealth.community.repository;

import com.mentalhealth.community.model.Signalement;
import com.mentalhealth.community.model.StatutSignalement;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SignalementRepository extends MongoRepository<Signalement, String> {

    List<Signalement> findAllByOrderByDateSignalementDesc();

    List<Signalement> findByStatutOrderByDateSignalementDesc(StatutSignalement statut);

    List<Signalement> findByPublicationIdAndStatut(String publicationId, StatutSignalement statut);

    boolean existsByPublicationIdAndSignaleurId(String publicationId, String signaleurId);

    void deleteByPublicationId(String publicationId);
}
