package com.example.EasyKartBackend.security;

import com.example.EasyKartBackend.entity.Role;
import com.example.EasyKartBackend.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
/**
 * Initializes system roles at application startup.
 * Ensures default roles always exist.
 */
@Component
public class RoleInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(RoleInitializer.class);
    private final RoleRepository roleRepository;
    public RoleInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }
    @Override
    public void run(String... args) {
        log.info("Initializing system roles...");
        String[] roles = {"ROLE_ADMIN", "ROLE_USER", "ROLE_SELLER", "ROLE_DELIVERY"};
        for (String r : roles) {
            roleRepository.findByName(r)
                    .orElseGet(() -> {
                        log.info("Creating missing role: {}", r);
                        Role role = new Role();
                        role.setName(r);
                        return roleRepository.save(role);
                    });
        }
        log.info("Role initialization completed.");
    }
}