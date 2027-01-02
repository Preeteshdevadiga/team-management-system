package com.team.backend.controller;

import com.team.backend.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CourseControllerTest {

    @Test
    void anotherInstitutionsCourseReturnsNotFound() {
        CourseRepository repository = mock(CourseRepository.class);
        // Course 2 belongs to another college, so nothing is found for college 1
        when(repository.findByIdAndInstitutionId(2L, 1L)).thenReturn(Optional.empty());

        Jwt jwt = Jwt.withTokenValue("test")
                .header("alg", "HS256")
                .claim("institutionId", 1L)
                .build();

        CourseController controller = new CourseController(repository);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.getCourse(2L, jwt));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(repository).findByIdAndInstitutionId(2L, 1L);
    }
}