package com.example.EasyKartBackend.service;
import com.example.EasyKartBackend.entity.Role;
import com.example.EasyKartBackend.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class RoleServiceTest {
    @Mock
    private RoleRepository roleRepository;
    @InjectMocks
    private RoleService roleService;
    private Role sampleRole;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        sampleRole = new Role();
        sampleRole.setName("ROLE_USER");
    }
    @Test
    void findByName_returnsRole() {
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(sampleRole));
        Optional<Role> roleOpt = roleService.findByName("ROLE_USER");
        assertTrue(roleOpt.isPresent());
        assertEquals("ROLE_USER", roleOpt.get().getName());
        verify(roleRepository).findByName("ROLE_USER");
    }
    @Test
    void findByName_roleNotFound_returnsEmpty() {
        when(roleRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());
        Optional<Role> roleOpt = roleService.findByName("UNKNOWN");
        assertFalse(roleOpt.isPresent());
    }
    @Test
    void save_roleSavedSuccessfully() {
        when(roleRepository.save(sampleRole)).thenReturn(sampleRole);
        Role saved = roleService.save(sampleRole);
        assertThat(saved).isEqualTo(sampleRole);
        verify(roleRepository).save(sampleRole);
    }
}