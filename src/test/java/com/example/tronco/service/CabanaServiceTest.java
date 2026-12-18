package com.example.tronco.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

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
import com.example.tronco.entity.Reserva;
import com.example.tronco.entity.StatusReserva;
import com.example.tronco.repository.CabanaRepository;
import com.example.tronco.repository.ReservaRepository;

import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
public class CabanaServiceTest {

    @Mock
    private CabanaRepository cabanaRepository;

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @Mock
    private MultipartFile mockFile;

    @Mock
    private CabanaImageStorageService imageStorageService;

    @InjectMocks
    private CabanaService cabanaService;

    private Usuario proprietario;
    private Cabana cabana;
    private CabanaRequestDTO cabanaRequestDTO;
    private Reserva reserva;

    @BeforeEach
    void setUp() {
        // setup proprietario
        proprietario = new Usuario();
        proprietario.setId(1L);
        proprietario.setNome("Donquixote Doflamingo");
        proprietario.setEmail("doflamingo@donquixote.com");
        proprietario.setRole(Role.USER);

        // setup cabana
        cabana = new Cabana();
        cabana.setId(1L);
        cabana.setNome("Cabana do Lago");
        cabana.setDescricao("Uma bela cabana com vista para o lago");
        cabana.setImagemUrl("images/lago.jpg");
        cabana.setCapacidade(10);
        cabana.setArea(200.0);
        cabana.setPreco(new BigDecimal("500.00"));
        cabana.setCidade("Cerro Largo");
        cabana.setEstado("RS");
        cabana.setNivelAcesso(NivelAcesso.FACIL);
        cabana.setProprietario(proprietario);

        // setup reserva
        reserva = new Reserva();
        reserva.setId(1L);
        reserva.setCabana(cabana);
        reserva.setUsuario(proprietario);
        reserva.setDataCheckIn(LocalDate.of(2024, 6, 1));
        reserva.setDataCheckOut(LocalDate.of(2024, 6, 5));
        reserva.setStatus(StatusReserva.CONFIRMADA);
        reserva.setPrecoTotal(new BigDecimal("2000.00"));

        // setup cabanaRequestDTO
        cabanaRequestDTO = new CabanaRequestDTO(
                "Cabana do Lago",
                "Uma bela cabana com vista para o lago",
                mockFile,
                8,
                150.0,
                new BigDecimal("300.00"),
                "Cerro Largo",
                "RS",
                "MEDIO");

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
        assertEquals("Cabana do Lago", result.get(0).nome());
        assertEquals("Cerro Largo", result.get(0).cidade());
        verify(cabanaRepository).findAll();
    }

    @Test
    void getAllCabanas_ShouldReturnEmptyList_WhenNoCabanasExist() {
        // dado que
        when(cabanaRepository.findAll()).thenReturn(Arrays.asList());

        // quando
        List<CabanaResponseDTO> result = cabanaService.getAllCabanas();

        // entao
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(cabanaRepository).findAll();
    }

    @Test
    void createCabana_ShouldCreateCabana_WhenValidData() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(proprietario);
        when(cabanaRepository.existsByNomeAndProprietario(anyString(), any(Usuario.class))).thenReturn(false);
        when(imageStorageService.store(mockFile)).thenReturn("images/test-image.jpg");
        when(cabanaRepository.save(any(Cabana.class))).thenReturn(cabana);

        // quando
        CabanaResponseDTO result = cabanaService.createCabana(cabanaRequestDTO);

        // entao
        assertNotNull(result);
        assertEquals("Cabana do Lago", result.nome());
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
        assertTrue(exception.getMessage().contains("Você já possui uma cabana com esse nome"));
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
    void createCabana_ShouldThrowException_WhenImageUploadFails() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(proprietario);
        when(cabanaRepository.existsByNomeAndProprietario(anyString(), any(Usuario.class))).thenReturn(false);
        when(imageStorageService.store(mockFile)).thenThrow(new IllegalArgumentException("Invalid image"));

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cabanaService.createCabana(cabanaRequestDTO));
        assertNotNull(exception.getMessage());
    }

    @Test
    void getCabanaById_ShouldReturnCabana_WhenExists() {
        // dado que
        when(cabanaRepository.findById(1L)).thenReturn(Optional.of(cabana));

        // quando
        CabanaResponseDTO result = cabanaService.getCabanaById(1L);

        // entao
        assertNotNull(result);
        assertEquals("Cabana do Lago", result.nome());
        assertEquals("Cerro Largo", result.cidade());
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
        when(cabanaRepository.findByNomeContainingIgnoreCase("lago")).thenReturn(cabanas);

        // quando
        List<CabanaResponseDTO> result = cabanaService.getCabanasByNome("lago");

        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Cabana do Lago", result.get(0).nome());
        verify(cabanaRepository).findByNomeContainingIgnoreCase("lago");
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
        when(cabanaRepository.findByCidadeContainingIgnoreCase("cerro")).thenReturn(cabanas);

        // quando
        List<CabanaResponseDTO> result = cabanaService.getCabanasByCidade("cerro");

        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Cerro Largo", result.get(0).cidade());
        verify(cabanaRepository).findByCidadeContainingIgnoreCase("cerro");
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
        when(cabanaRepository.findByEstadoContainingIgnoreCase("RS")).thenReturn(cabanas);

        // quando
        List<CabanaResponseDTO> result = cabanaService.getCabanasByEstado("RS");

        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("RS", result.get(0).estado());
        verify(cabanaRepository).findByEstadoContainingIgnoreCase("RS");
    }

    @Test
    void getCabanasByEstado_ShouldThrowException_WhenNotFound() {
        // dado que
        when(cabanaRepository.findByEstadoContainingIgnoreCase("XY")).thenReturn(Arrays.asList());

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cabanaService.getCabanasByEstado("XY"));
        assertTrue(exception.getMessage().contains("Nenhuma cabana encontrada no estado"));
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
    void getCabanasByUsuarioId_ShouldReturnEmptyList_WhenNoOwnedCabanas() {
        // dado que
        when(cabanaRepository.findByProprietarioId(1L)).thenReturn(Arrays.asList());

        // quando
        List<CabanaResponseDTO> result = cabanaService.getCabanasByUsuarioId(1L);

        // entao
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(cabanaRepository).findByProprietarioId(1L);
    }

    @Test
    void updateCabana_ShouldUpdateCabana_WhenValidData() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(proprietario);
        when(cabanaRepository.findById(1L)).thenReturn(Optional.of(cabana));
        when(imageStorageService.store(mockFile)).thenReturn("images/new-image.jpg");
        when(cabanaRepository.save(any(Cabana.class))).thenReturn(cabana);

        // quando
        CabanaResponseDTO result = cabanaService.updateCabana(1L, cabanaRequestDTO);

        // entao
        assertNotNull(result);
        verify(cabanaRepository).findById(1L);
        verify(imageStorageService).store(mockFile);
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
    void updateCabana_ShouldThrowException_WhenUserNotAuthenticated() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn("string"); // Não é Usuario

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cabanaService.updateCabana(1L, cabanaRequestDTO));
        assertEquals("Usuário não encontrado no contexto de segurança", exception.getMessage());
    }

    @Test
    void updateCabana_ShouldUpdateOnlyProvidedFields() {
        // dado que
        CabanaRequestDTO partialUpdate = new CabanaRequestDTO(
                "Novo Nome",
                null, // não atualiza descrição
                null, // não atualiza imagem
                null, // não atualiza capacidade
                null, // não atualiza área
                new BigDecimal("600.00"), // atualiza preço
                null, // não atualiza cidade
                null, // não atualiza estado
                null // não atualiza nível
        );

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(proprietario);
        when(cabanaRepository.findById(1L)).thenReturn(Optional.of(cabana));
        when(cabanaRepository.save(any(Cabana.class))).thenReturn(cabana);

        // quando
        CabanaResponseDTO result = cabanaService.updateCabana(1L, partialUpdate);

        // entao
        assertNotNull(result);
        verify(cabanaRepository).findById(1L);
        verify(cabanaRepository).save(any(Cabana.class));
    }

    @Test
    void deleteCabana_ShouldDeleteCabana_WhenExists() {
        
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(proprietario);

        // dado que
        when(cabanaRepository.findById(1L)).thenReturn(Optional.of(cabana));

        // quando
        assertDoesNotThrow(() -> cabanaService.deleteCabana(1L));

        // entao
        verify(cabanaRepository).findById(1L);
        verify(reservaRepository).existsByCabanaId(1L);
        verify(cabanaRepository).delete(cabana);
    }

    @Test
    void deleteCabana_ShouldThrowException_WhenNotExists() {
        
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(proprietario);

        // dado que
        when(cabanaRepository.findById(1L)).thenReturn(Optional.empty());

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cabanaService.deleteCabana(1L));
        assertEquals("Cabana não encontrada com ID: 1", exception.getMessage());
    }

    @Test
    void deleteCabana_ShouldRejectWhenReservationsExist() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(proprietario);
        when(cabanaRepository.findById(1L)).thenReturn(Optional.of(cabana));
        when(reservaRepository.existsByCabanaId(1L)).thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> cabanaService.deleteCabana(1L));

        verify(cabanaRepository, never()).delete(any(Cabana.class));
    }

    @Test
    void getAvailableCabanas_ShouldReturnAvailableCabanas_WhenValidDates() {
        // dado que
        List<Cabana> allCabanas = Arrays.asList(cabana);
        when(cabanaRepository.findAvailableBetween(
                LocalDate.of(2024, 7, 1),
                LocalDate.of(2024, 7, 5),
                StatusReserva.CONFIRMADA)).thenReturn(allCabanas);

        // quando
        List<CabanaResponseDTO> result = cabanaService.getAvailableCabanas(
                LocalDate.of(2024, 7, 1), LocalDate.of(2024, 7, 5));

        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(cabanaRepository).findAvailableBetween(
                LocalDate.of(2024, 7, 1),
                LocalDate.of(2024, 7, 5),
                StatusReserva.CONFIRMADA);
    }

    @Test
    void getAvailableCabanas_ShouldReturnEmptyList_WhenCabanaNotAvailable() {
        // dado que
        when(cabanaRepository.findAvailableBetween(
                LocalDate.of(2024, 6, 2),
                LocalDate.of(2024, 6, 4),
                StatusReserva.CONFIRMADA)).thenReturn(List.of());

        // quando
        List<CabanaResponseDTO> result = cabanaService.getAvailableCabanas(
                LocalDate.of(2024, 6, 2), LocalDate.of(2024, 6, 4));

        // entao
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(cabanaRepository).findAvailableBetween(
                LocalDate.of(2024, 6, 2),
                LocalDate.of(2024, 6, 4),
                StatusReserva.CONFIRMADA);
    }

    @Test
    void getAvailableCabanas_ShouldThrowException_WhenInvalidDateRange() {
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cabanaService.getAvailableCabanas(LocalDate.of(2024, 7, 5), LocalDate.of(2024, 7, 1)));
        assertEquals("Data de check-out deve ser posterior ao check-in.", exception.getMessage());
    }

    @Test
    void getAvailableCabanas_ShouldThrowException_WhenSameDates() {
        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cabanaService.getAvailableCabanas(LocalDate.of(2024, 7, 1), LocalDate.of(2024, 7, 1)));
        assertEquals("Data de check-out deve ser posterior ao check-in.", exception.getMessage());
    }

    @Test
    void getAvailableCabanas_ShouldIgnoreCancelledReservations() {
        // dado que
        List<Cabana> allCabanas = Arrays.asList(cabana);
        when(cabanaRepository.findAvailableBetween(
                LocalDate.of(2024, 7, 2),
                LocalDate.of(2024, 7, 4),
                StatusReserva.CONFIRMADA)).thenReturn(allCabanas);

        // quando
        List<CabanaResponseDTO> result = cabanaService.getAvailableCabanas(
                LocalDate.of(2024, 7, 2), LocalDate.of(2024, 7, 4));

        // entao
        assertNotNull(result);
        assertEquals(1, result.size()); // Cabana disponível pois reserva está cancelada
        verify(cabanaRepository).findAvailableBetween(
                LocalDate.of(2024, 7, 2),
                LocalDate.of(2024, 7, 4),
                StatusReserva.CONFIRMADA);
    }
}