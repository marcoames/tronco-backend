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
import com.example.tronco.dto.ReservaRequestDTO;
import com.example.tronco.dto.ReservaResponseDTO;
import com.example.tronco.entity.Reserva;
import com.example.tronco.entity.StatusReserva;
import com.example.tronco.entity.Role;
import com.example.tronco.entity.Usuario;
import com.example.tronco.entity.Cabana;
import com.example.tronco.entity.NivelAcesso;
import com.example.tronco.repository.ReservaRepository;
import com.example.tronco.repository.CabanaRepository;

import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
public class ReservaServiceTest {

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private CabanaRepository cabanaRepository;

    @InjectMocks
    private ReservaService reservaService;

    private Usuario usuario;
    private Cabana cabana;
    private Reserva reserva;
    private ReservaRequestDTO reservaRequestDTO;

    @BeforeEach
    void setUp() {
        // setup usuario
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Donquixote Doflamingo");
        usuario.setEmail("doflamingo@donquixote.com");
        usuario.setRole(Role.USER);

        cabana = new Cabana();
        cabana.setId(1L);
        cabana.setNome("Cabana do Lago");
        cabana.setDescricao("Uma bela cabana com vista para o lago");
        cabana.setImagemUrl("images/lago.jpg");
        cabana.setCapacidade(10);
        cabana.setArea(200.0);
        cabana.setPreco(new BigDecimal("100.00"));
        cabana.setCidade("Cerro Largo");
        cabana.setEstado("RS");
        cabana.setNivelAcesso(NivelAcesso.FACIL);
        cabana.setProprietario(usuario);

        // setup reserva
        reserva = new Reserva();
        reserva.setId(1L);
        reserva.setUsuario(usuario);
        reserva.setCabana(cabana);
        LocalDate reservationStart = LocalDate.now().plusDays(40);
        reserva.setDataCheckIn(reservationStart);
        reserva.setDataCheckOut(reservationStart.plusDays(4));
        reserva.setStatus(StatusReserva.CONFIRMADA);
        reserva.setPrecoTotal(new BigDecimal("400.00"));

        // setup reservaRequestDTO
        reservaRequestDTO = new ReservaRequestDTO(
                1L,
                reservationStart.plusDays(10),
                reservationStart.plusDays(14));

        // setup security context
        SecurityContextHolder.setContext(securityContext);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getAllReservas_ShouldReturnListOfReservas() {
        // dado que
        List<Reserva> reservas = Arrays.asList(reserva);
        when(reservaRepository.findAll()).thenReturn(reservas);

        // quando
        List<ReservaResponseDTO> result = reservaService.getAllReservas();

        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(reservaRepository).findAll();
    }

    @Test
    void getReservaById_ShouldReturnReserva_WhenExists() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);

        // dado que
        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reserva));

        // quando
        ReservaResponseDTO result = reservaService.getReservaById(1L);

        // entao
        assertNotNull(result);
        assertEquals(1L, result.id());
        verify(reservaRepository).findById(1L);
    }

    @Test
    void getReservaById_ShouldThrowException_WhenNotExists() {
        // dado que
        when(reservaRepository.findById(1L)).thenReturn(Optional.empty());

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> reservaService.getReservaById(1L));
        assertEquals("Reserva com ID 1 não encontrada", exception.getMessage());
    }

    @Test
    void getReservasByUsuarioId_ShouldReturnReservas_WhenExists() {
        // dado que
        List<Reserva> reservas = Arrays.asList(reserva);
        when(reservaRepository.findByUsuarioId(1L)).thenReturn(reservas);

        // quando
        List<ReservaResponseDTO> result = reservaService.getReservasByUsuarioId(1L);

        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(reservaRepository).findByUsuarioId(1L);
    }

    @Test
    void getReservasByUsuarioId_ShouldThrowException_WhenNotFound() {
        // dado que
        when(reservaRepository.findByUsuarioId(1L)).thenReturn(Arrays.asList());

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> reservaService.getReservasByUsuarioId(1L));
        assertTrue(exception.getMessage().contains("Nenhuma reserva encontrada para o usuário com ID"));
    }

    @Test
    void getReservasByCabanaId_ShouldReturnReservas_WhenExists() {
        // dado que
        List<Reserva> reservas = Arrays.asList(reserva);
        when(reservaRepository.findByCabanaId(1L)).thenReturn(reservas);

        // quando
        List<ReservaResponseDTO> result = reservaService.getReservasByCabanaId(1L);

        // entao
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(reservaRepository).findByCabanaId(1L);
    }

    @Test
    void getReservasByCabanaId_ShouldThrowException_WhenNotFound() {
        // dado que
        when(reservaRepository.findByCabanaId(1L)).thenReturn(Arrays.asList());

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> reservaService.getReservasByCabanaId(1L));
        assertTrue(exception.getMessage().contains("Nenhuma reserva encontrada para a cabana com ID"));
    }

    @Test
    void createReserva_ShouldCreateReserva_WhenValidData() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);
        when(cabanaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cabana));
        when(reservaRepository.findOverlappingReservations(
                eq(1L), eq(StatusReserva.CONFIRMADA), any(LocalDate.class), any(LocalDate.class), isNull()))
                .thenReturn(Arrays.asList());
        when(reservaRepository.save(any(Reserva.class))).thenReturn(reserva);

        // quando
        ReservaResponseDTO result = reservaService.createReserva(reservaRequestDTO);

        // entao
        assertNotNull(result);
        assertEquals(new BigDecimal("400.00"), result.precoTotal());
        verify(cabanaRepository).findByIdForUpdate(1L);
        verify(reservaRepository).save(any(Reserva.class));
    }

    @Test
    void createReserva_ShouldThrowException_WhenCabanaNotFound() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);
        when(cabanaRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> reservaService.createReserva(reservaRequestDTO));
        assertTrue(exception.getMessage().contains("Cabana com ID 1 não encontrada"));
    }

    @Test
    void createReserva_ShouldThrowException_WhenCabanaAlreadyReserved() {
        // dado que
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);
        when(cabanaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cabana));
        when(reservaRepository.findOverlappingReservations(
                eq(1L), eq(StatusReserva.CONFIRMADA), any(LocalDate.class), any(LocalDate.class), isNull()))
                .thenReturn(Arrays.asList(reserva));

        ReservaRequestDTO conflictingRequest = new ReservaRequestDTO(
                1L,
                reserva.getDataCheckIn().plusDays(2),
                reserva.getDataCheckOut().plusDays(2));

        // quando e entao
        ResourceConflictException exception = assertThrows(ResourceConflictException.class,
                () -> reservaService.createReserva(conflictingRequest));
        assertEquals("A cabana já está reservada nesse período.", exception.getMessage());
    }

    @Test
    void createReserva_ShouldThrowException_WhenInvalidDates() {
        ReservaRequestDTO invalidRequest = new ReservaRequestDTO(
                1L,
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(10));

        // quando e entao
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> reservaService.createReserva(invalidRequest));
        assertEquals("Data de check-out deve ser posterior ao check-in.", exception.getMessage());
    }

    @Test
    void createReserva_ShouldRejectPastCheckIn() {
        ReservaRequestDTO pastRequest = new ReservaRequestDTO(
                1L,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.createReserva(pastRequest));

        assertEquals("A data de check-in não pode estar no passado.", exception.getMessage());
        verifyNoInteractions(cabanaRepository, reservaRepository);
    }

    @Test
    void updateReserva_ShouldUpdateReserva_WhenValidData() {

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);

        // dado que
        Reserva futureReserva = new Reserva();
        futureReserva.setId(1L);
        futureReserva.setUsuario(usuario);
        futureReserva.setCabana(cabana);
        futureReserva.setDataCheckIn(LocalDate.now().plusDays(100)); // 100 dias no futuro
        futureReserva.setDataCheckOut(LocalDate.now().plusDays(150));
        futureReserva.setStatus(StatusReserva.CONFIRMADA);
        futureReserva.setPrecoTotal(new BigDecimal("1000.00"));

        when(reservaRepository.findById(1L)).thenReturn(Optional.of(futureReserva));
        when(cabanaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cabana));
        when(reservaRepository.findOverlappingReservations(
                eq(1L), eq(StatusReserva.CONFIRMADA), any(LocalDate.class), any(LocalDate.class), eq(1L)))
                .thenReturn(Arrays.asList());
        when(reservaRepository.save(any(Reserva.class))).thenReturn(futureReserva);

        ReservaRequestDTO updateRequest = new ReservaRequestDTO(
                1L,
                LocalDate.now().plusDays(12),
                LocalDate.now().plusDays(17));

        // quando
        ReservaResponseDTO result = reservaService.updateReserva(1L, updateRequest);

        // entao
        assertNotNull(result);
        assertEquals(new BigDecimal("500.00"), result.precoTotal());
        verify(reservaRepository).findById(1L);
        verify(reservaRepository).save(any(Reserva.class));
    }

    @Test
    void updateReserva_ShouldThrowException_WhenReservaNotFound() {

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);

        // dado que
        when(reservaRepository.findById(1L)).thenReturn(Optional.empty());

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> reservaService.updateReserva(1L, reservaRequestDTO));
        assertEquals("Reserva com ID 1 não encontrada", exception.getMessage());
    }

    @Test
    void updateReserva_ShouldThrowException_WhenReservaNotConfirmed() {

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);

        // dado que
        reserva.setStatus(StatusReserva.CANCELADA);
        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reserva));

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> reservaService.updateReserva(1L, reservaRequestDTO));
        assertEquals("Somente reservas confirmadas podem ser atualizadas.", exception.getMessage());
    }

    @Test
    void cancelReserva_ShouldCancelReserva_WhenExists() {

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);

        // dado que
        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reserva));
        when(reservaRepository.save(any(Reserva.class))).thenReturn(reserva);

        // quando
        ReservaResponseDTO result = reservaService.cancelReserva(1L);

        // entao
        assertNotNull(result);
        verify(reservaRepository).findById(1L);
        verify(reservaRepository).save(any(Reserva.class));
    }

    @Test
    void cancelReserva_ShouldThrowException_WhenReservaNotFound() {

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);

        // dado que
        when(reservaRepository.findById(1L)).thenReturn(Optional.empty());

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> reservaService.cancelReserva(1L));
        assertEquals("Reserva com ID 1 não encontrada", exception.getMessage());
    }

    @Test
    void cancelReserva_ShouldThrowException_WhenAlreadyCancelled() {

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);

        // dado que
        reserva.setStatus(StatusReserva.CANCELADA);
        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reserva));

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> reservaService.cancelReserva(1L));
        assertEquals("A reserva já está cancelada.", exception.getMessage());
    }

    @Test
    void deleteReserva_ShouldDeleteReserva_WhenExists() {

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);

        // dado que
        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reserva));

        // quando
        reservaService.deleteReserva(1L);

        // entao
        verify(reservaRepository).findById(1L);
        verify(reservaRepository).delete(reserva);
    }

    @Test
    void deleteReserva_ShouldThrowException_WhenNotExists() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);

        // dado que
        when(reservaRepository.findById(1L)).thenReturn(Optional.empty());

        // quando e entao
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> reservaService.deleteReserva(1L));
        assertEquals("Reserva com ID 1 não encontrada", exception.getMessage());
    }
}
