package com.example.EasyKartBackend.controller;
import com.example.EasyKartBackend.dto.UserDTO;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class UserProfileControllerTest {
    @Mock
    private UserService userService;
    @InjectMocks
    private UserProfileController userProfileController;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }
    @Test
    void getProfile_existingUser_returnsUserDTO() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("testuser");
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setAddress("123 Road");
        user.setPincode("456789");
        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        ResponseEntity<UserDTO> response = userProfileController.getProfile(auth);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        UserDTO dto = response.getBody();
        assertNotNull(dto);
        assertEquals("testuser", dto.getUsername());
        assertEquals("test@example.com", dto.getEmail());
    }
    @Test
    void getProfile_userNotFound_throwsException() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("unknownuser");
        when(userService.findByUsername("unknownuser")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> userProfileController.getProfile(auth));
    }
    @Test
    void updateProfile_existingUser_updatesAndReturnsDTO() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("testuser");
        UserDTO inputDto = new UserDTO("testuser", "newemail@example.com", "New Address", "123456");
        User updatedUser = new User();
        updatedUser.setUsername("testuser");
        updatedUser.setEmail("newemail@example.com");
        updatedUser.setAddress("New Address");
        updatedUser.setPincode("123456");
        when(userService.updateUserProfile("testuser", inputDto)).thenReturn(updatedUser);
        ResponseEntity<UserDTO> response = userProfileController.updateProfile(inputDto, auth);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        UserDTO resultDto = response.getBody();
        assertNotNull(resultDto);
        assertEquals("testuser", resultDto.getUsername());
        assertEquals("newemail@example.com", resultDto.getEmail());
    }
}