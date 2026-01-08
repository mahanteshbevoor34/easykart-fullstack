package com.example.EasyKartBackend.controller;

import com.example.EasyKartBackend.dto.LoginRequest;
import com.example.EasyKartBackend.dto.RegisterRequest;
import com.example.EasyKartBackend.entity.Role;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.repository.RoleRepository;
import com.example.EasyKartBackend.security.JwtUtil;
import com.example.EasyKartBackend.service.UserService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Content;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
/**
 * Authentication controller responsible for:
 * - User registration
 * - User login
 * - Token generation
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "1. Authentication", description = "Handles user registration, login and JWT token generation.")
public class AuthController {
    private final UserService userService;
    private final RoleRepository roleRepository;
    private final JwtUtil jwtUtil;
    public AuthController(
            @Autowired UserService userService,
            @Autowired RoleRepository roleRepository,
            @Autowired JwtUtil jwtUtil
    ) {
        this.userService = userService;
        this.roleRepository = roleRepository;
        this.jwtUtil = jwtUtil;
    }
    // ------------------------------------------------------------
    // 🔐 REGISTER USER
    // ------------------------------------------------------------
    /**
     * Registers a new user with validated input data.
     *
     * @param req JSON request body containing user registration details
     * @return Registered User object with CREATED status
     */
    @Operation(
            summary = "Register a new user",
            description = "Registers a user by validating input data, assigning roles, hashing password, and storing in DB."
    )
    @ApiResponse(responseCode = "201", description = "User registered successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody RegisterRequest req) {
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(req.getPassword());
        user.setEmail(req.getEmail());
        user.setAddress(req.getAddress());
        user.setPincode(req.getPincode());
        // Fetch roles from DB
        Set<Role> roles = new HashSet<>();
        for (String rName : req.getRoles()) {
            Role role = roleRepository.findByName(rName)
                    .orElseThrow(() -> new RuntimeException("Role not found: " + rName));
            roles.add(role);
        }
        user.setRoles(roles);
        User saved = userService.registerUser(user, req.getRoles());
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }
    // ------------------------------------------------------------
    // 🔐 LOGIN USER
    // ------------------------------------------------------------
    /**
     * Authenticates a user using username & password.
     * If valid → generates JWT token + returns user roles.
     *
     * @param loginData JSON request containing username and password
     * @return JWT token, roles, and username OR UNAUTHORIZED status
     */
    @Operation(
            summary = "Login user",
            description = "Authenticates the user and returns a JWT token with user roles."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Login successful",
            content = @Content(schema = @Schema(example = """
                   {
                     "token": "jwt-token-here",
                     "roles": ["ROLE_USER"],
                     "username": "john"
                   }
               """))
    )
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest loginData) {
        Optional<User> userOpt = userService.findByUsername(loginData.getUsername());
        if (userOpt.isPresent() && userService.isPasswordValid(userOpt.get(), loginData.getPassword())) {
            User user = userOpt.get();
            List<String> roleNames = user.getRoles().stream()
                    .map(Role::getName)
                    .toList();
            String token = jwtUtil.generateToken(
                    user.getUsername(),
                    String.join(",", roleNames)
            );
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("roles", roleNames);
            result.put("username", user.getUsername());
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}