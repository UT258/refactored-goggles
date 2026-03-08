package com.claiminsight360;

import com.claiminsight360.entity.Role;
import com.claiminsight360.entity.User;
import com.claiminsight360.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedDataConfig {

    @Bean
    CommandLineRunner seedAdmin(UserRepository userRepository) {
        return args -> userRepository.findByEmail("admin@claiminsight360.com")
                .orElseGet(() -> userRepository.save(User.builder()
                        .name("System Admin")
                        .email("admin@claiminsight360.com")
                        .password("admin123")
                        .role(Role.ADMIN)
                        .phone("0000000000")
                        .build()));
    }
}
