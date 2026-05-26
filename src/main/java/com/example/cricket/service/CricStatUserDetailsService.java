package com.example.cricket.service;

import com.example.cricket.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CricStatUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    // Explicit constructor added here to fix the compilation error
    public CricStatUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + username));
    }
}