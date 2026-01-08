package com.example.EasyKartBackend.service;
import com.example.EasyKartBackend.dto.UserDTO;
import com.example.EasyKartBackend.entity.*;
import com.example.EasyKartBackend.entity.Order;
import com.example.EasyKartBackend.exception.ResourceNotFoundException;
import com.example.EasyKartBackend.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CartRepository cartRepository;
    @Mock private OrderRepository orderRepository;
    @InjectMocks private UserService userService;
    private User user;
    private Role role;
    @BeforeEach
    void init() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("encodedPwd");
        role = new Role();
        role.setName("ROLE_USER");
    }
    @Test
    void testFindAllUsers() {
        List<User> users = List.of(user);
        when(userRepository.findAll()).thenReturn(users);
        List<User> found = userService.findAllUsers();
        assertThat(found).hasSize(1);
        verify(userRepository).findAll();
    }
    @Test
    void testFindByUsername_found() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        Optional<User> found = userService.findByUsername("testuser");
        assertTrue(found.isPresent());
        assertEquals("testuser", found.get().getUsername());
    }
    @Test
    void testFindByUsername_notFound() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());
        Optional<User> found = userService.findByUsername("missing");
        assertFalse(found.isPresent());
    }
    @Test
    void testUpdateUserProfile_success() {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("email@test.com");
        userDTO.setAddress("123 Road");
        userDTO.setPincode("123456");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        User updated = userService.updateUserProfile("testuser", userDTO);
        assertEquals("email@test.com", updated.getEmail());
        assertEquals("123 Road", updated.getAddress());
        assertEquals("123456", updated.getPincode());
    }
    @Test
    void testUpdateUserProfile_userNotFound() {
        when(userRepository.findByUsername("someuser")).thenReturn(Optional.empty());
        UserDTO userDTO = new UserDTO();
        assertThrows(ResourceNotFoundException.class, () -> userService.updateUserProfile("someuser", userDTO));
    }
    @Test
    void testRegisterUser_success() {
        when(passwordEncoder.encode("plainPass")).thenReturn("encodedPass");
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(role));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setPassword("plainPass");
        Set<String> roles = Set.of("ROLE_USER");
        User registeredUser = userService.registerUser(newUser, roles);
        assertEquals("encodedPass", registeredUser.getPassword());
        assertThat(registeredUser.getRoles()).hasSize(1).contains(role);
    }
    @Test
    void testPasswordValidation() {
        when(passwordEncoder.matches("wrongPass", "encodedPwd")).thenReturn(false);
        when(passwordEncoder.matches("correctPass", "encodedPwd")).thenReturn(true);
        assertFalse(userService.isPasswordValid(user, "wrongPass"));
        assertTrue(userService.isPasswordValid(user, "correctPass"));
    }
    @Test
    void testRemoveUser_deletesAssociatedEntities() {
        Long userId = 1L;
        Cart cart = new Cart();
        cart.setId(11L);
        Order order = new Order();
        order.setId(22L);
        when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
        when(orderRepository.findByUserId(userId)).thenReturn(List.of(order));
        doNothing().when(orderRepository).deleteById(order.getId());
        doNothing().when(cartRepository).deleteById(cart.getId());
        doNothing().when(userRepository).deleteById(userId);
        userService.removeUser(userId);
        verify(orderRepository).deleteById(order.getId());
        verify(cartRepository).deleteById(cart.getId());
        verify(userRepository).deleteById(userId);
    }
    // Similarly you can add tests for approveSeller, approveDeliveryBoy, declineSeller, declineDeliveryBoy ...
}