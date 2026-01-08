package com.example.EasyKartBackend.controller;
import com.example.EasyKartBackend.dto.LoginRequest;
import com.example.EasyKartBackend.dto.RegisterRequest;
import com.example.EasyKartBackend.entity.Role;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.security.JwtUtil;
import com.example.EasyKartBackend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
class AuthControllerTest {
    @Mock
    UserService userService;
    @Mock
    RoleRepository roleRepository;
    @Mock
    JwtUtil jwtUtil;
    @InjectMocks AuthController authController;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }
    @Test
    void register_success() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("alice");
        req.setPassword("secret");
        req.setEmail("alice@mail.com");
        req.setAddress("road");
        req.setPincode("11");
        req.setRoles(Set.of("ROLE_USER", "ROLE_SELLER"));
        Role r1 = new Role(); r1.setName("ROLE_USER");
        Role r2 = new Role(); r2.setName("ROLE_SELLER");
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(r1));
        when(roleRepository.findByName("ROLE_SELLER")).thenReturn(Optional.of(r2));
        User user = new User();
        user.setUsername("alice");
        when(userService.registerUser(any(User.class), eq(req.getRoles())))
                .thenReturn(user);
        ResponseEntity<User> response = authController.register(req);
        assertEquals(201, response.getStatusCodeValue());
        assertEquals("alice", response.getBody().getUsername());
    }
    @Test
    void register_roleNotFound_throws() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("bob");
        req.setPassword("pw");
        req.setRoles(Set.of("ROLE_MISSING"));
        when(roleRepository.findByName("ROLE_MISSING"))
                .thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authController.register(req);
        });
        assertTrue(ex.getMessage().contains("Role not found"));
    }
    @Test
    void login_success() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("alice");
        loginRequest.setPassword("secret");
        User user = new User();
        user.setUsername("alice");
        Role role = new Role();
        role.setName("ROLE_USER");
        user.setRoles(Set.of(role));
        when(userService.findByUsername("alice")).thenReturn(Optional.of(user));
        when(userService.isPasswordValid(user, "secret")).thenReturn(true);
        when(jwtUtil.generateToken(eq("alice"), anyString())).thenReturn("jwt-token-here");
        ResponseEntity<Map<String, Object>> response = authController.login(loginRequest);
        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("jwt-token-here", body.get("token"));
        assertEquals(List.of("ROLE_USER"), body.get("roles"));
        assertEquals("alice", body.get("username"));
    }
    @Test
    void login_invalidCredentials_noUser() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("bob");
        loginRequest.setPassword("wrong");
        when(userService.findByUsername("bob")).thenReturn(Optional.empty());
        ResponseEntity<Map<String, Object>> response = authController.login(loginRequest);
        assertEquals(401, response.getStatusCodeValue());
        assertNull(response.getBody());
    }
    @Test
    void login_invalidCredentials_wrongPassword() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("alice");
        loginRequest.setPassword("bad");
        User user = new User();
        user.setUsername("alice");
        user.setRoles(Set.of());
        when(userService.findByUsername("alice")).thenReturn(Optional.of(user));
        when(userService.isPasswordValid(user, "bad")).thenReturn(false);
        ResponseEntity<Map<String, Object>> response = authController.login(loginRequest);
        assertEquals(401, response.getStatusCodeValue());
        assertNull(response.getBody());
    }
}