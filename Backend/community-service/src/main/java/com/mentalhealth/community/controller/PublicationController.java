package com.mentalhealth.community.controller;
import com.mentalhealth.community.dto.*; import com.mentalhealth.community.model.*;
import com.mentalhealth.community.service.PublicationService; import lombok.RequiredArgsConstructor;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/posts") @RequiredArgsConstructor
public class PublicationController {
    private final PublicationService service;
    @PostMapping public ResponseEntity<Publication> create(@RequestBody PublicationRequest req){ return ResponseEntity.status(201).body(service.create(req)); }
    @GetMapping("/{id}") public Publication get(@PathVariable String id){ return service.get(id); }
    @GetMapping("/{id}/comments") public List<Commentaire> comments(@PathVariable String id){ return service.comments(id); }
    @PostMapping("/{id}/comments") public ResponseEntity<Commentaire> addComment(@PathVariable String id, @RequestBody CommentaireRequest req){ req.setPublicationId(id); return ResponseEntity.status(201).body(service.addComment(req)); }
    @PostMapping("/{id}/reactions") public ResponseEntity<Reaction> addReaction(@PathVariable String id, @RequestBody ReactionRequest req){ req.setPublicationId(id); return ResponseEntity.status(201).body(service.addReaction(req)); }
    @GetMapping("/{id}/reactions") public List<Reaction> reactions(@PathVariable String id){ return service.reactions(id); }
}
