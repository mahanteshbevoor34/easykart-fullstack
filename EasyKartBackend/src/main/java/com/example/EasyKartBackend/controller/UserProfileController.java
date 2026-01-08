package com.example.EasyKartBackend.controller;

import com.example.EasyKartBackend.dto.UserDTO;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/user")
@Tag(name = "User Profile", description = "Endpoints for viewing and updating user profile information")
public class UserProfileController {
    private final UserService userService;
    public UserProfileController(@Autowired UserService userService) {
        this.userService = userService;
    }
    // ========================= GET PROFILE =========================
    @Operation(
            summary = "Get logged-in user's profile",
            description = "Returns the profile information of the authenticated user.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile fetched successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = UserDTO.class))),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    @GetMapping("/profile")
    public ResponseEntity<UserDTO> getProfile(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        UserDTO userDTO = new UserDTO(
                user.getUsername(),
                user.getEmail(),
                user.getAddress(),
                user.getPincode()
        );
        return ResponseEntity.ok(userDTO);
    }
    // ======================== UPDATE PROFILE =======================
    @Operation(
            summary = "Update user profile",
            description = "Allows the authenticated user to update their profile information.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile updated successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = UserDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid data provided"),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    @PutMapping("/profile/update")
    public ResponseEntity<UserDTO> updateProfile(
            @RequestBody UserDTO userDTO,
            Authentication authentication
    ) {
        String username = authentication.getName();
        User updatedUser = userService.updateUserProfile(username, userDTO);
        UserDTO updatedDTO = new UserDTO(
                updatedUser.getUsername(),
                updatedUser.getEmail(),
                updatedUser.getAddress(),
                updatedUser.getPincode()
        );
        return ResponseEntity.ok(updatedDTO);
    }
}