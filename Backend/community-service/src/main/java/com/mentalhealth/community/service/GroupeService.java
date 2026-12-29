package com.mentalhealth.community.service;
import com.mentalhealth.community.client.UserClient;
import com.mentalhealth.community.dto.*; import com.mentalhealth.community.exception.NotFoundException;
import com.mentalhealth.community.model.*; import com.mentalhealth.community.repository.*;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service;
import java.time.LocalDateTime; import java.util.List;
@Service @RequiredArgsConstructor
public class GroupeService {
    private final GroupeRepository groupeRepo; private final MembreGroupeRepository membreRepo; private final UserClient userClient;
    public List<Groupe> list(){ return groupeRepo.findAll(); }
    public Groupe get(String id){ return groupeRepo.findById(id).orElseThrow(() -> new NotFoundException("Groupe introuvable : " + id)); }
    public Groupe create(GroupeRequest req){
        // Synchrone Feign : on vérifie que le créateur existe. Si User tombe, fallback -> on continue (mode dégradé).
        try { userClient.getUserById(req.getCreateurId()); } catch(Exception e){ System.out.println("[FEIGN] User indisponible : " + e.getMessage()); }
        Groupe g = Groupe.builder().nom(req.getNom()).description(req.getDescription()).createurId(req.getCreateurId()).dateCreation(LocalDateTime.now()).build();
        return groupeRepo.save(g);
    }
    public MembreGroupe join(String groupeId, String utilisateurId){
        get(groupeId);
        if(membreRepo.existsByGroupeIdAndUtilisateurId(groupeId, utilisateurId)) throw new RuntimeException("Déjà membre");
        return membreRepo.save(MembreGroupe.builder().groupeId(groupeId).utilisateurId(utilisateurId).dateAdhesion(LocalDateTime.now()).build());
    }
    public List<MembreGroupe> members(String groupeId){ get(groupeId); return membreRepo.findByGroupeId(groupeId); }
}
