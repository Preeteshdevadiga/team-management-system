package com.team.backend.security;

import com.team.backend.entity.StaffUser;
import com.team.backend.repository.StaffUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;

@RestController
public class AuthController {

    public record LoginRequest(String username, String password) {}

    private final AuthenticationManager authenticationManager;
    private final StaffUserRepository staffUserRepository;
    private final JwtEncoder jwtEncoder;

    public AuthController(AuthenticationManager authenticationManager,
                          StaffUserRepository staffUserRepository,
                          JwtEncoder jwtEncoder) {
        this.authenticationManager = authenticationManager;
        this.staffUserRepository = staffUserRepository;
        this.jwtEncoder = jwtEncoder;
    }

    @PostMapping("/api/v1/auth/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password");
        }

        StaffUser staff = staffUserRepository.findByUsername(request.username()).orElseThrow();
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(staff.getUsername())
                .claim("institutionId", staff.getInstitutionId())
                .claim("role", staff.getRole())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return Map.of("token", token);
    }
}