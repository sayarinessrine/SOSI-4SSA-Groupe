package com.mentalhealth.community.service;
import com.mentalhealth.community.dto.SignalementRequest; import com.mentalhealth.community.exception.NotFoundException;
import com.mentalhealth.community.model.Signalement; import com.mentalhealth.community.repository.*;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service;
import java.time.LocalDateTime; import java.util.List;
@Service @RequiredArgsConstructor
public class SignalementService {
    private final SignalementRepository repo; private final PublicationRepository pubRepo;
    public Signalement create(SignalementRequest req){
        if(!pubRepo.existsById(req.getPublicationId())) throw new NotFoundException("Publication introuvable");
        return repo.save(Signalement.builder().publicationId(req.getPublicationId()).signaleurId(req.getSignaleurId()).motif(req.getMotif()).dateSignalement(LocalDateTime.now()).build());
    }
    public List<Signalement> list(){ return repo.findAll(); }
}
