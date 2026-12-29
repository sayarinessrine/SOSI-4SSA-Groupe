package com.esprit.microservice.cycle_service.controller;

import com.esprit.microservice.cycle_service.service.CentreService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Centres d'aide", description = "Centres fournis par AIDE-DON-SERVICE (appel OpenFeign via Eureka) ; 503 si ce service est indisponible")
@RequestMapping("/api/symptomes/centres")
public class CentreController {

    private final CentreService centreService;

    public CentreController(CentreService centreService) {
        this.centreService = centreService;
    }

    @GetMapping
    public List<Map<String, Object>> centres() {
        return centreService.centres();
    }

    @GetMapping("/{id}")
    public Map<String, Object> centre(@PathVariable Long id) {
        return centreService.centre(id);
    }

    @GetMapping("/region/{region}")
    public List<Map<String, Object>> parRegion(@PathVariable String region) {
        return centreService.centresParRegion(region);
    }
}