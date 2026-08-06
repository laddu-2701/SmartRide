package com.carpooling.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.carpooling.model.AppUser;
import com.carpooling.repository.AppUserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createAdmin(AppUserRepository repository, PasswordEncoder encoder) {
        return args -> {
            
     System.out.println("========== DataInitializer Started ==========");

            if (repository.findByEmailIgnoreCase("admin@gmail.com").isEmpty()) {

                AppUser admin = new AppUser();
                admin.setName("Administrator");
                admin.setEmail("admin@gmail.com");
                admin.setPhone("9999999999");
                admin.setPasswordHash(encoder.encode("admin123"));
                admin.setRole("ADMIN");

                repository.save(admin);

                System.out.println("✅ Default Admin Created");
            }
        };
    }
}