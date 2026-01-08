package com.example.EasyKartBackend.controller;

import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import java.security.Principal;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class AdminControllerTest {
    @Mock
    private UserService userService;
    @InjectMocks
    private AdminController adminController;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }
    @Test
    void getPendingSellers_returnsList() {
        List<User> users = List.of(new User(), new User());
        when(userService.getPendingSellers()).thenReturn(users);
        ResponseEntity<List<User>> response = adminController.getPendingSellers();
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2, response.getBody().size());
    }
    @Test
    void getPendingDeliveryBoys_returnsList() {
        List<User> users = List.of(new User());
        when(userService.getPendingDeliveryBoys()).thenReturn(users);
        ResponseEntity<List<User>> response = adminController.getPendingDeliveryBoys();
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
    }
    @Test
    void requestSeller_success() {
        Principal principal = () -> "bob";
        User user = new User();
        user.setUsername("bob");
        user.setSellerApproved(false);
        user.setSellerRequested(false);
        when(userService.findByUsername("bob")).thenReturn(Optional.of(user));
        ResponseEntity<String> response = adminController.requestSeller(principal, "bob");
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("Seller request submitted"));
        assertTrue(user.getSellerRequested());
    }
    @Test
    void requestSeller_wrongUser_forbidden() {
        Principal principal = () -> "bob";
        ResponseEntity<String> response = adminController.requestSeller(principal, "alice");
        assertEquals(403, response.getStatusCodeValue());
    }
    @Test
    void requestSeller_alreadyApproved_badRequest() {
        Principal principal = () -> "bob";
        User user = new User();
        user.setUsername("bob");
        user.setSellerApproved(true);
        when(userService.findByUsername("bob")).thenReturn(Optional.of(user));
        ResponseEntity<String> response = adminController.requestSeller(principal, "bob");
        assertEquals(400, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("already an approved seller"));
    }
    @Test
    void requestSeller_alreadyRequested_badRequest() {
        Principal principal = () -> "bob";
        User user = new User();
        user.setUsername("bob");
        user.setSellerApproved(false);
        user.setSellerRequested(true);
        when(userService.findByUsername("bob")).thenReturn(Optional.of(user));
        ResponseEntity<String> response = adminController.requestSeller(principal, "bob");
        assertEquals(400, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("already submitted"));
    }
    @Test
    void requestDeliveryBoy_success() {
        Principal principal = () -> "bob";
        User user = new User();
        user.setUsername("bob");
        user.setDeliveryBoy(false);
        user.setDeliveryRequested(false);
        when(userService.findByUsername("bob")).thenReturn(Optional.of(user));
        ResponseEntity<String> response = adminController.requestDeliveryBoy(principal, "bob");
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("Delivery Boy request submitted"));
        assertTrue(user.getDeliveryRequested());
    }
    @Test
    void requestDeliveryBoy_wrongUser_forbidden() {
        Principal principal = () -> "bob";
        ResponseEntity<String> response = adminController.requestDeliveryBoy(principal, "alice");
        assertEquals(403, response.getStatusCodeValue());
    }
    @Test
    void requestDeliveryBoy_alreadyApproved_badRequest() {
        Principal principal = () -> "bob";
        User user = new User();
        user.setUsername("bob");
        user.setDeliveryBoy(true);
        when(userService.findByUsername("bob")).thenReturn(Optional.of(user));
        ResponseEntity<String> response = adminController.requestDeliveryBoy(principal, "bob");
        assertEquals(400, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("already an approved delivery boy"));
    }
    @Test
    void requestDeliveryBoy_alreadyRequested_badRequest() {
        Principal principal = () -> "bob";
        User user = new User();
        user.setUsername("bob");
        user.setDeliveryBoy(false);
        user.setDeliveryRequested(true);
        when(userService.findByUsername("bob")).thenReturn(Optional.of(user));
        ResponseEntity<String> response = adminController.requestDeliveryBoy(principal, "bob");
        assertEquals(400, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("already submitted"));
    }
    @Test
    void approveSeller_success() {
        User user = new User();
        user.setId(7L);
        when(userService.approveSeller(7L)).thenReturn(user);
        ResponseEntity<User> response = adminController.approveSeller(7L);
        assertEquals(200, response.getStatusCodeValue());
        assertSame(user, response.getBody());
    }
    @Test
    void declineSeller_success() {
        User user = new User();
        user.setId(99L);
        when(userService.declineSeller(99L)).thenReturn(user);
        ResponseEntity<User> response = adminController.declineSeller(99L);
        assertEquals(200, response.getStatusCodeValue());
        assertSame(user, response.getBody());
    }
    @Test
    void declineDeliveryBoy_success() {
        User user = new User();
        user.setId(88L);
        when(userService.declineDeliveryBoy(88L)).thenReturn(user);
        ResponseEntity<User> response = adminController.declineDeliveryBoy(88L);
        assertEquals(200, response.getStatusCodeValue());
        assertSame(user, response.getBody());
    }
    @Test
    void approveDeliveryBoy_success() {
        User user = new User();
        user.setId(77L);
        when(userService.approveDeliveryBoy(77L)).thenReturn(user);
        ResponseEntity<User> response = adminController.approveDeliveryBoy(77L);
        assertEquals(200, response.getStatusCodeValue());
        assertSame(user, response.getBody());
    }
    @Test
    void removeUser_success() {
        doNothing().when(userService).removeUser(123L);
        ResponseEntity<Void> response = adminController.removeUser(123L);
        assertEquals(204, response.getStatusCodeValue());
        verify(userService).removeUser(123L);
    }
    @Test
    void getAllUsers_success() {
        List<User> allUsers = List.of(new User());
        when(userService.findAllUsers()).thenReturn(allUsers);
        ResponseEntity<List<User>> response = adminController.getAllUsers();
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
    }
}