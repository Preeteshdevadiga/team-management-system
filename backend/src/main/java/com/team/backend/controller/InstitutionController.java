package com.team.backend.controller;

import com.team.backend.entity.Institution;
import com.team.backend.service.InstitutionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/institutions")
@CrossOrigin(origins = "http://localhost:5173")
public class InstitutionController {

    private final InstitutionService institutionService;

    public InstitutionController(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Institution createInstitution(@Valid @RequestBody Institution institution) {
        return institutionService.createInstitution(institution);
    }

    @GetMapping
    public List<Institution> getAllInstitutions(@AuthenticationPrincipal Jwt jwt) {
        return List.of(institutionService.getInstitutionById(institutionId(jwt)));
    }

    @GetMapping("/{id}")
    public Institution getInstitutionById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        if (!id.equals(institutionId(jwt))) {
            throw notFound();
        }
        return institutionService.getInstitutionById(id);
    }

    @GetMapping("/code/{code}")
    public Institution getInstitutionByCode(@PathVariable String code, @AuthenticationPrincipal Jwt jwt) {
        Institution institution = institutionService.getInstitutionByCode(code);
        if (!institution.getId().equals(institutionId(jwt))) {
            throw notFound();
        }
        return institution;
    }

    private Long institutionId(Jwt jwt) {
        Number id = jwt.getClaim("institutionId");
        return id.longValue();
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Institution not found");
    }
}