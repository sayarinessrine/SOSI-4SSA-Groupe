package com.mentalhealth.community.controller;
import com.mentalhealth.community.dto.SignalementRequest; import com.mentalhealth.community.model.Signalement;
import com.mentalhealth.community.service.SignalementService; import lombok.RequiredArgsConstructor;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/reports") @RequiredArgsConstructor
public class SignalementController {
    private final SignalementService service;
    @PostMapping public ResponseEntity<Signalement> create(@RequestBody SignalementRequest req){ return ResponseEntity.status(201).body(service.create(req)); }
    @GetMapping public List<Signalement> list(){ return service.list(); }
}
