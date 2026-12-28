package com.team.backend.controller;

import com.team.backend.entity.Institution;
import com.team.backend.service.InstitutionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/institutions")
@CrossOrigin(origins = "http://localhost:5173")
public class InstitutionController {

    private final InstitutionService institutionService;

    public InstitutionController(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    // Create a new institution
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Institution createInstitution(@RequestBody Institution institution) {
        return institutionService.createInstitution(institution);
    }

    // Get all institutions
    @GetMapping
    public List<Institution> getAllInstitutions() {
        return institutionService.getAllInstitutions();
    }

    // Get institution by ID
    @GetMapping("/{id}")
    public Institution getInstitutionById(@PathVariable Long id) {
        return institutionService.getInstitutionById(id);
    }

    // Get institution by code
    @GetMapping("/code/{code}")
    public Institution getInstitutionByCode(@PathVariable String code) {
        return institutionService.getInstitutionByCode(code);
    }
}