package com.example.demo;

import com.example.demo.entity.Category;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication // Clean and simple
public class AlaaApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlaaApplication.class, args);
    }

    @Bean
    CommandLineRunner start(CategoryRepository categoryRepo, UserRepository userRepo) {
        return args -> {
            // Create Categories
            if (categoryRepo.count() == 0) {
                categoryRepo.save(new Category(null, "Hardware"));
                categoryRepo.save(new Category(null, "Storage"));
                categoryRepo.save(new Category(null, "Networking"));
                categoryRepo.save(new Category(null, "Audio"));
            }

            // Create Admin
            if (userRepo.findByUsername("admin") == null) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword("admin123"); 
                admin.setRole("ROLE_ADMIN");
                userRepo.save(admin);
                System.out.println(">>> ADMIN CREATED: admin / admin123 <<<");
            }
        };
    }
}