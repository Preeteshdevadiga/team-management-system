package com.team.backend.security;

import com.team.backend.entity.StaffUser;
import com.team.backend.repository.StaffUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class StaffUserDetailsService implements UserDetailsService {

    private final StaffUserRepository staffUserRepository;

    public StaffUserDetailsService(StaffUserRepository staffUserRepository) {
        this.staffUserRepository = staffUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        StaffUser staff = staffUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));

        return User.withUsername(staff.getUsername())
                .password(staff.getPasswordHash())
                .roles(staff.getRole())
                .build();
    }
}