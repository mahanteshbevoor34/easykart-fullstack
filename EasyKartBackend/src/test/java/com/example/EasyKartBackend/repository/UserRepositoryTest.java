package com.example.EasyKartBackend.repository;
import com.example.EasyKartBackend.entity.Role;
import com.example.EasyKartBackend.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
@DataJpaTest
class UserRepositoryTest {
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    private User user;
    @BeforeEach
    void setup() {
        Role seller = new Role();
        seller.setName("ROLE_SELLER");
        roleRepository.save(seller);
        Role delivery = new Role();
        delivery.setName("ROLE_DELIVERY");
        roleRepository.save(delivery);
        user = new User();
        user.setUsername("john");
        user.setEmail("john@example.com");
        user.setPassword("pass");
        user.setPincode("560001");
        user.setSellerRequested(true);
        user.setSellerApproved(false);
        user.setDeliveryRequested(true);
        user.setDeliveryBoy(false);
        user.setRoles(Set.of(seller, delivery));
        userRepository.save(user);
    }
    @Test
    void testFindByUsername() {
        Optional<User> result = userRepository.findByUsername("john");
        assertThat(result).isPresent();
    }
    @Test
    void testFindByEmail() {
        Optional<User> result = userRepository.findByEmail("john@example.com");
        assertThat(result).isPresent();
    }
    @Test
    void testFindPendingSellers() {
        List<User> sellers = userRepository.findBySellerRequestedTrueAndSellerApprovedFalse();
        assertThat(sellers).hasSize(1);
    }
    @Test
    void testFindPendingDeliveryBoys() {
        List<User> list = userRepository.findByDeliveryRequestedTrueAndDeliveryBoyFalse();
        assertThat(list).hasSize(1);
    }
    @Test
    void testFindDeliveryBoyByRoleAndPincode() {
        List<User> list = userRepository.findByRoles_NameAndPincode("ROLE_DELIVERY", "560001");
        assertThat(list).hasSize(1);
    }
}