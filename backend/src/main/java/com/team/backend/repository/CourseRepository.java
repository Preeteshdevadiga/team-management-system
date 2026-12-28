package com.team.backend.repository;

import com.team.backend.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByInstitutionId(Long institutionId);

    Optional<Course> findByIdAndInstitutionId(Long id, Long institutionId);
}