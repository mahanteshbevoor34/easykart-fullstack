package com.example.EasyKartBackend.service;

import com.example.EasyKartBackend.entity.Role;
import com.example.EasyKartBackend.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
/**
 * Service responsible for managing user roles.
 * Provides methods to fetch and persist roles in the system.
 */
@Service
public class RoleService {
    private static final Logger log = LoggerFactory.getLogger(RoleService.class);
    private final RoleRepository roleRepository;
    public RoleService(@Autowired RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }
    /**
     * Finds a role by its name.
     *
     * @param name the role name (e.g., ROLE_USER, ROLE_ADMIN)
     * @return Optional containing the role if found, else empty
     */
    public Optional<Role> findByName(String name) {
        log.info("Fetching role with name: {}", name);
        return roleRepository.findByName(name);
    }
    /**
     * Saves or updates a role.
     *
     * @param role the Role entity to save
     * @return saved Role entity
     */
    public Role save(Role role) {
        log.info("Saving role: {}", role.getName());
        return roleRepository.save(role);
    }
}