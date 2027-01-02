package com.team.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "institution_id", nullable = false)
    private Long institutionId;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;

    public Long getId() { return id; }
    public Long getInstitutionId() { return institutionId; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public int getTotalSeats() { return totalSeats; }
}