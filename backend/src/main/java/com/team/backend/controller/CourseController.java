package com.team.backend.controller;

import com.team.backend.entity.Course;
import com.team.backend.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {

    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @GetMapping
    public List<Course> getCourses(@AuthenticationPrincipal Jwt jwt) {
        return courseRepository.findByInstitutionId(institutionId(jwt));
    }

    @GetMapping("/{id}")
    public Course getCourse(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return courseRepository.findByIdAndInstitutionId(id, institutionId(jwt))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    private Long institutionId(Jwt jwt) {
        Number id = jwt.getClaim("institutionId");
        return id.longValue();
    }
}