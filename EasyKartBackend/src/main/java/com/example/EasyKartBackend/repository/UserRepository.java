package com.example.EasyKartBackend.repository;
import com.example.EasyKartBackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
/**
 * Repository for managing User entity.
 * Supports role-based and approval-based search operations.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByRoles_NameAndSellerApproved(String roleName, Boolean sellerApproved);
    List<User> findByRoles_NameAndPincode(String roleName, String pincode);
    List<User> findByRoles_Name(String roleName);
    List<User> findByRoles_NameAndDeliveryBoy(String roleName, boolean isDeliveryBoy);
    List<User> findBySellerRequested(Boolean sellerRequested);
    /**
     * All users who requested seller role but not approved.
     */
    List<User> findBySellerRequestedTrueAndSellerApprovedFalse();
    /**
     * All users who requested delivery role but not approved.
     */
    List<User> findByDeliveryRequestedTrueAndDeliveryBoyFalse();
}