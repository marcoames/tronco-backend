package com.example.tronco.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.tronco.dto.UsuarioRequestDTO;
import com.example.tronco.dto.UsuarioResponseDTO;
import com.example.tronco.entity.Role;
import com.example.tronco.entity.Usuario;
import com.example.tronco.repository.UsuarioRepository;
import com.example.tronco.repository.CabanaRepository;
import com.example.tronco.repository.ReservaRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CabanaRepository cabanaRepository;

    @Mock
    private ReservaRepository reservaRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private SecurityContext securityContext;
    
    @Mock
    private Authentication authentication;
    
    @InjectMocks
    private UsuarioService usuarioService;
    
    private Usuario usuario;
    private UsuarioRequestDTO usuarioRequestDTO;
    
    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Donquixote Doflamingo");
        usuario.setEmail("doflamingo@donquixote.com");
        usuario.setSenha("heavenly123");
        usuario.setRole(Role.USER);
        
        usuarioRequestDTO = new UsuarioRequestDTO("Donquixote Doflamingo", "doflamingo@donquixote.com", "heavenly123");
        
        SecurityContextHolder.setContext(securityContext);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext(); // limpa o contexto de seguranca apos cada teste
    }

    
    @Test
    void getAllUsers_ShouldReturnListOfUsuarios() {
        // dado que
        List<Usuario> usuarios = Arrays.asList(usuario);
        when(usuarioRepository.findAll()).thenReturn(usuarios);
        
        // quando
        List<UsuarioResponseDTO> result = usuarioService.getAllUsers();
        
        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Donquixote Doflamingo", result.get(0).nome());
        assertEquals("doflamingo@donquixote.com", result.get(0).email());
        verify(usuarioRepository).findAll();
    }
    
    @Test
    void getUserById_ShouldReturnUsuario_WhenExists() {
        // dado que
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        
        // quando
        UsuarioResponseDTO result = usuarioService.getUserById(1L);
        
        // entao
        assertNotNull(result);
        assertEquals("Donquixote Doflamingo", result.nome());
        assertEquals("doflamingo@donquixote.com", result.email());
        verify(usuarioRepository).findById(1L);
    }
    
    @Test
    void getUserById_ShouldThrowException_WhenNotExists() {
        // dado que
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());
        
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> usuarioService.getUserById(1L));
        assertEquals("Usuário não encontrado", exception.getMessage());
    }
    
    @Test
    void getUserByEmail_ShouldReturnUsuario_WhenExists() {
        // dado que
        when(usuarioRepository.findByEmail("doflamingo@donquixote.com")).thenReturn(Optional.of(usuario));
        
        // quando
        Usuario result = usuarioService.getUserByEmail("doflamingo@donquixote.com");
        
        // entao
        assertNotNull(result);
        assertEquals("Donquixote Doflamingo", result.getNome());
        verify(usuarioRepository).findByEmail("doflamingo@donquixote.com");
    }
    
    @Test
    void createUser_ShouldReturnSavedUsuario_WhenEmailNotExists() {
        // dado que
        when(usuarioRepository.existsByEmail("doflamingo@donquixote.com")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        
        // quando
        Usuario result = usuarioService.createUser(usuario);
        
        // entao
        assertNotNull(result);
        assertEquals("Donquixote Doflamingo", result.getNome());
        verify(usuarioRepository).existsByEmail("doflamingo@donquixote.com");
        verify(usuarioRepository).save(usuario);
    }
    
    @Test
    void createUser_ShouldThrowException_WhenEmailExists() {
        // dado que
        when(usuarioRepository.existsByEmail("doflamingo@donquixote.com")).thenReturn(true);
        
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> usuarioService.createUser(usuario));
        assertTrue(exception.getMessage().contains("Já existe uma conta"));
    }
    
    @Test
    void updateUser_ShouldUpdateAndReturnUsuario() {
        // dado que
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByEmail("doflamingo@donquixote.com")).thenReturn(false);
        when(passwordEncoder.encode("novaSenha")).thenReturn("senhaCriptografada");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        
        UsuarioRequestDTO updateDTO = new UsuarioRequestDTO("João Atualizado", "doflamingo@donquixote.com", "novaSenha");
        
        // quando
        UsuarioResponseDTO result = usuarioService.updateUser(1L, updateDTO);
        
        // entao
        assertNotNull(result);
        verify(usuarioRepository).findById(1L);
        verify(passwordEncoder).encode("novaSenha");
        verify(usuarioRepository).save(any(Usuario.class));
    }
    
    @Test
    void deleteUser_ShouldDeleteUsuario_WhenExists() {
        // dado que
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(cabanaRepository.existsByProprietarioId(1L)).thenReturn(false);
        when(reservaRepository.existsByUsuarioId(1L)).thenReturn(false);
        
        // quando
        assertDoesNotThrow(() -> usuarioService.deleteUser(1L));
        
        // entao
        verify(usuarioRepository).findById(1L);
        verify(usuarioRepository).delete(usuario);
    }
    
    @Test
    void deleteUser_ShouldThrowException_WhenNotExists() {
        // dado que
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());
        
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> usuarioService.deleteUser(1L));
        assertTrue(exception.getMessage().contains("Usuário não encontrado"));
    }

    @Test
    void deleteUser_ShouldRejectWhenUserHasCabins() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(cabanaRepository.existsByProprietarioId(1L)).thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> usuarioService.deleteUser(1L));

        verify(usuarioRepository, never()).delete(any(Usuario.class));
    }
    
    @Test
    void getProfile_ShouldReturnCurrentUser_WhenAuthenticated() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(usuario);
        
        // quando
        UsuarioResponseDTO result = usuarioService.getProfile();
        
        // entao
        assertNotNull(result);
        assertEquals("Donquixote Doflamingo", result.nome());
        assertEquals("doflamingo@donquixote.com", result.email());
    }
    
    @Test
    void getProfile_ShouldThrowException_WhenNotAuthenticated() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(null);
        
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> usuarioService.getProfile());
        assertEquals("Usuário não autenticado", exception.getMessage());
    }
}