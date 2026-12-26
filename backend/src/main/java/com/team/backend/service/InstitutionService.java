package com.team.backend.service;

import com.team.backend.entity.Institution;
import com.team.backend.repository.InstitutionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstitutionService {

    private final InstitutionRepository institutionRepository;

    public InstitutionService(InstitutionRepository institutionRepository) {
        this.institutionRepository = institutionRepository;
    }

    // Create a new institution
    public Institution createInstitution(Institution institution) {

        if (institutionRepository.existsByCode(institution.getCode())) {
            throw new RuntimeException("Institution code already exists");
        }

        return institutionRepository.save(institution);
    }

    // Get all institutions
    public List<Institution> getAllInstitutions() {
        return institutionRepository.findAll();
    }

    // Get institution by ID
    public Institution getInstitutionById(Long id) {
        return institutionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Institution not found"));
    }

    // Get institution by code
    public Institution getInstitutionByCode(String code) {
        return institutionRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Institution not found"));
    }
}