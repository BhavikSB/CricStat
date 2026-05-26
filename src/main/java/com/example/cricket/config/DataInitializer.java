package com.example.cricket.config;

import com.example.cricket.entity.User;
import com.example.cricket.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByUsername("admin").isEmpty()) {
            
            User adminUser = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123")) 
                    .role("ADMIN")
                    .enabled(true)
                    .build();

            userRepository.save(adminUser);
            System.out.println("====== DEFAULT ADMIN USER CREATED ======");
        }
    }
}