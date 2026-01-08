package com.example.EasyKartBackend.repository;
import com.example.EasyKartBackend.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
/**
 * Repository for Role entity.
 */
public interface RoleRepository extends JpaRepository<Role, Long> {
    /**
     * Find a role by name, e.g. ROLE_USER.
     */
    Optional<Role> findByName(String name);
}