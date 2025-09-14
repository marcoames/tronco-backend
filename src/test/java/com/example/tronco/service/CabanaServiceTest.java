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
import org.springframework.web.multipart.MultipartFile;

import com.example.tronco.dto.CabanaRequestDTO;
import com.example.tronco.dto.CabanaResponseDTO;
import com.example.tronco.entity.Cabana;
import com.example.tronco.entity.NivelAcesso;
import com.example.tronco.entity.Role;
import com.example.tronco.entity.Usuario;
import com.example.tronco.repository.CabanaRepository;

@ExtendWith(MockitoExtension.class)
public class CabanaServiceTest {

    @Mock
    private CabanaRepository cabanaRepository;
    
    @Mock
    private SecurityContext securityContext;
    
    @Mock
    private Authentication authentication;
    
    @Mock
    private MultipartFile mockFile;
    
    @InjectMocks
    private CabanaService cabanaService;
    
    private Usuario proprietario;
    private Cabana cabana;
    private CabanaRequestDTO cabanaRequestDTO;

    @BeforeEach
    void setUp() {
        // setup proprietario
        proprietario = new Usuario();
        proprietario.setId(1L);
        proprietario.setNome("Monkey D. Luffy");
        proprietario.setEmail("luffy@strawhat.com");
        proprietario.setRole(Role.USER);
        
        // setup cabana
        cabana = new Cabana();
        cabana.setId(1L);
        cabana.setNome("Cabana Going Merry");
        cabana.setDescricao("Cabana dos Chapéus de Palha");
        cabana.setImagemUrl("images/sunny.jpg");
        cabana.setCapacidade(10);
        cabana.setArea(200.0);
        cabana.setPreco(500.0);
        cabana.setCidade("Water 7");
        cabana.setEstado("GL");
        cabana.setNivelAcesso(NivelAcesso.FACIL);
        cabana.setProprietario(proprietario);
        
        // setup cabanaRequestDTO
        cabanaRequestDTO = new CabanaRequestDTO(
            "Cabana Going Merry",
            "Primeira cabana da tripulação",
            mockFile,
            8,
            150.0,
            300.0,
            "East Blue",
            "EB",
            "MEDIO"
        );
        
        // setup security context
        SecurityContextHolder.setContext(securityContext);
    }
    
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    
    @Test
    void getAllCabanas_ShouldReturnListOfCabanas() {
        // dado que
        List<Cabana> cabanas = Arrays.asList(cabana);
        when(cabanaRepository.findAll()).thenReturn(cabanas);
        
        // quando
        List<CabanaResponseDTO> result = cabanaService.getAllCabanas();
        
        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Cabana Going Merry", result.get(0).nome());
        assertEquals("Water 7", result.get(0).cidade());
        verify(cabanaRepository).findAll();
    }

    @Test
    void createCabana_ShouldCreateCabana_WhenValidData() throws Exception {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(proprietario);
        when(cabanaRepository.existsByNomeAndProprietario(anyString(), any(Usuario.class))).thenReturn(false);
        when(mockFile.getOriginalFilename()).thenReturn("test-image.jpg");
        when(mockFile.getInputStream()).thenReturn(java.io.InputStream.nullInputStream());
        when(cabanaRepository.save(any(Cabana.class))).thenReturn(cabana);
        
        // quando
        CabanaResponseDTO result = cabanaService.createCabana(cabanaRequestDTO);
        
        // entao
        assertNotNull(result);
        assertEquals("Cabana Going Merry", result.nome());
        verify(cabanaRepository).existsByNomeAndProprietario(anyString(), any(Usuario.class));
        verify(cabanaRepository).save(any(Cabana.class));
    }
    
    @Test
    void createCabana_ShouldThrowException_WhenNomeAlreadyExists() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(proprietario);
        when(cabanaRepository.existsByNomeAndProprietario(anyString(), any(Usuario.class))).thenReturn(true);
        
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> cabanaService.createCabana(cabanaRequestDTO));
        assertTrue(exception.getMessage().contains("Você já possui uma cabana com o nome"));
    }
    
    @Test
    void createCabana_ShouldThrowException_WhenUserNotAuthenticated() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn("string"); // Não é Usuario
        
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> cabanaService.createCabana(cabanaRequestDTO));
        assertEquals("Usuário não encontrado no contexto de segurança", exception.getMessage());
    }
    
    @Test
    void getCabanaById_ShouldReturnCabana_WhenExists() {
        // dado que
        when(cabanaRepository.findById(1L)).thenReturn(Optional.of(cabana));
        
        // quando
        CabanaResponseDTO result = cabanaService.getCabanaById(1L);
        
        // entao
        assertNotNull(result);
        assertEquals("Cabana Going Merry", result.nome());
        assertEquals("Water 7", result.cidade());
        verify(cabanaRepository).findById(1L);
    }
    
    @Test
    void getCabanaById_ShouldThrowException_WhenNotExists() {
        // dado que
        when(cabanaRepository.findById(1L)).thenReturn(Optional.empty());
        
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> cabanaService.getCabanaById(1L));
        assertEquals("Cabana não encontrada com ID: 1", exception.getMessage());
    }
    
    @Test
    void getCabanasByNome_ShouldReturnCabanas_WhenExists() {
        // dado que
        List<Cabana> cabanas = Arrays.asList(cabana);
        when(cabanaRepository.findByNomeContainingIgnoreCase("sunny")).thenReturn(cabanas);
        
        // quando
        List<CabanaResponseDTO> result = cabanaService.getCabanasByNome("sunny");
        
        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Cabana Going Merry", result.get(0).nome());
        verify(cabanaRepository).findByNomeContainingIgnoreCase("sunny");
    }
    
    @Test
    void getCabanasByNome_ShouldThrowException_WhenNotFound() {
        // dado que
        when(cabanaRepository.findByNomeContainingIgnoreCase("inexistente")).thenReturn(Arrays.asList());
        
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> cabanaService.getCabanasByNome("inexistente"));
        assertTrue(exception.getMessage().contains("Nenhuma cabana encontrada com nome contendo"));
    }
    
    @Test
    void getCabanasByCidade_ShouldReturnCabanas_WhenExists() {
        // dado que
        List<Cabana> cabanas = Arrays.asList(cabana);
        when(cabanaRepository.findByCidadeContainingIgnoreCase("water")).thenReturn(cabanas);
        
        // quando
        List<CabanaResponseDTO> result = cabanaService.getCabanasByCidade("water");
        
        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Water 7", result.get(0).cidade());
        verify(cabanaRepository).findByCidadeContainingIgnoreCase("water");
    }
    
    @Test
    void getCabanasByCidade_ShouldThrowException_WhenNotFound() {
        // dado que
        when(cabanaRepository.findByCidadeContainingIgnoreCase("inexistente")).thenReturn(Arrays.asList());
        
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> cabanaService.getCabanasByCidade("inexistente"));
        assertTrue(exception.getMessage().contains("Nenhuma cabana encontrada na cidade"));
    }
    
    @Test
    void getCabanasByEstado_ShouldReturnCabanas_WhenExists() {
        // dado que
        List<Cabana> cabanas = Arrays.asList(cabana);
        when(cabanaRepository.findByEstadoContainingIgnoreCase("GL")).thenReturn(cabanas);
        
        // quando
        List<CabanaResponseDTO> result = cabanaService.getCabanasByEstado("GL");
        
        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("GL", result.get(0).estado());
        verify(cabanaRepository).findByEstadoContainingIgnoreCase("GL");
    }

    
    @Test
    void getCabanasByUsuarioId_ShouldReturnCabanas_WhenExists() {
        // dado que
        List<Cabana> cabanas = Arrays.asList(cabana);
        when(cabanaRepository.findByProprietarioId(1L)).thenReturn(cabanas);
        
        // quando
        List<CabanaResponseDTO> result = cabanaService.getCabanasByUsuarioId(1L);
        
        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).proprietarioId());
        verify(cabanaRepository).findByProprietarioId(1L);
    }

    
    @Test
    void updateCabana_ShouldUpdateCabana_WhenValidData() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(proprietario);
        when(cabanaRepository.findById(1L)).thenReturn(Optional.of(cabana));
        when(cabanaRepository.existsByNomeAndProprietario(anyString(), any(Usuario.class))).thenReturn(false);
        when(cabanaRepository.save(any(Cabana.class))).thenReturn(cabana);
        
        // quando
        CabanaResponseDTO result = cabanaService.updateCabana(1L, cabanaRequestDTO);
        
        // entao
        assertNotNull(result);
        verify(cabanaRepository).findById(1L);
        verify(cabanaRepository).save(any(Cabana.class));
    }
    
    @Test
    void updateCabana_ShouldThrowException_WhenCabanaNotFound() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(proprietario);
        when(cabanaRepository.findById(1L)).thenReturn(Optional.empty());
        
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> cabanaService.updateCabana(1L, cabanaRequestDTO));
        assertEquals("Cabana não encontrada com ID: 1", exception.getMessage());
    }

    
    @Test
    void deleteCabana_ShouldDeleteCabana_WhenExists() {
        // dado que
        when(cabanaRepository.existsById(1L)).thenReturn(true);
        
        // quando
        assertDoesNotThrow(() -> cabanaService.deleteCabana(1L));
        
        // entao
        verify(cabanaRepository).existsById(1L);
        verify(cabanaRepository).deleteById(1L);
    }
    
    @Test
    void deleteCabana_ShouldThrowException_WhenNotExists() {
        // dadao que
        when(cabanaRepository.existsById(1L)).thenReturn(false);
        
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> cabanaService.deleteCabana(1L));
        assertEquals("Cabana não encontrada com ID: 1", exception.getMessage());
    }
    

    // mudar para pesquisa por disponibilidade quando implementar
    @Test
    void getAvailableCabanas_ShouldThrowUnsupportedOperation() {
        // quando e entao
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class, 
            () -> cabanaService.getAvailableCabanas("2024-01-01", "2024-01-07"));
        assertEquals("Unimplemented method 'getAvailableCabanas'", exception.getMessage());
    }
}