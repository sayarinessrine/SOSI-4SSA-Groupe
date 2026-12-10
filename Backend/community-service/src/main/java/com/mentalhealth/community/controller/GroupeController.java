package com.mentalhealth.community.controller;
import com.mentalhealth.community.dto.*; import com.mentalhealth.community.model.*;
import com.mentalhealth.community.service.*; import lombok.RequiredArgsConstructor;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/groups") @RequiredArgsConstructor
public class GroupeController {
    private final GroupeService service; private final PublicationService pubService;
    @GetMapping public List<Groupe> list(){ return service.list(); }
    @GetMapping("/{id}") public Groupe get(@PathVariable String id){ return service.get(id); }
    @PostMapping public ResponseEntity<Groupe> create(@RequestBody GroupeRequest req){ return ResponseEntity.status(201).body(service.create(req)); }
    @PostMapping("/{id}/join") public ResponseEntity<MembreGroupe> join(@PathVariable String id, @RequestParam String utilisateurId){ return ResponseEntity.status(201).body(service.join(id, utilisateurId)); }
    @GetMapping("/{id}/members") public List<MembreGroupe> members(@PathVariable String id){ return service.members(id); }
    @GetMapping("/{id}/posts") public List<Publication> posts(@PathVariable String id){ return pubService.byGroupe(id); }
}
