package com.example.tronco.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.example.tronco.entity.Reserva;
import com.example.tronco.entity.StatusReserva;
import com.example.tronco.entity.Usuario;
import com.example.tronco.entity.Role;
import com.example.tronco.entity.Cabana;
import com.example.tronco.dto.ReservaRequestDTO;
import com.example.tronco.dto.ReservaResponseDTO;
import com.example.tronco.mapper.ReservaMapper;
import com.example.tronco.repository.CabanaRepository;
import com.example.tronco.repository.ReservaRepository;

@Service
public class ReservaService implements IReservaService {
    private final ReservaRepository reservaRepository;
    private final CabanaRepository cabanaRepository;

    public ReservaService(ReservaRepository reservaRepository, CabanaRepository cabanaRepository) {
        this.reservaRepository = reservaRepository;
        this.cabanaRepository = cabanaRepository;
    }

    @Override
    public List<ReservaResponseDTO> getAllReservas() {
        return reservaRepository.findAll()
                .stream()
                .map(ReservaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ReservaResponseDTO getReservaById(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva com ID " + id + " não encontrada"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Usuario currentUser = (Usuario) authentication.getPrincipal();

        if (!currentUser.getRole().equals(Role.ADMIN) &&
                !reserva.getUsuario().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Acesso negado");
        }

        return ReservaMapper.toDTO(reserva);
    }

    @Override
    public List<ReservaResponseDTO> getReservasByUsuarioId(Long usuarioId) {
        List<Reserva> reservas = reservaRepository.findAll().stream()
                .filter(reserva -> reserva.getUsuario().getId().equals(usuarioId))
                .collect(Collectors.toList());
        if (reservas.isEmpty()) {
            throw new RuntimeException("Nenhuma reserva encontrada para o usuário com ID " + usuarioId);
        }
        return reservas.stream()
                .map(ReservaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReservaResponseDTO> getReservasByCabanaId(Long cabanaId) {
        List<Reserva> reservas = reservaRepository.findByCabanaId(cabanaId);
        if (reservas.isEmpty()) {
            throw new RuntimeException("Nenhuma reserva encontrada para a cabana com ID " + cabanaId);
        }
        return reservas.stream()
                .map(ReservaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ReservaResponseDTO createReserva(ReservaRequestDTO reservaRequest) {

        // pega o user autenticado
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof Usuario)) {
            throw new RuntimeException("Usuário não encontrado no contexto de segurança");
        }
        Usuario usuario = (Usuario) principal;

        // pega a cabana usando o cabanaId do request
        Cabana cabana = cabanaRepository.findById(reservaRequest.cabanaId())
                .orElseThrow(
                        () -> new RuntimeException("Cabana com ID " + reservaRequest.cabanaId() + " não encontrada"));

        LocalDate checkIn = reservaRequest.dataCheckIn();
        LocalDate checkOut = reservaRequest.dataCheckOut();

        // verifica se tem conflito com alguma reserva confirmada existente
        boolean isOverlapping = reservaRepository.findByCabanaId(reservaRequest.cabanaId()).stream()
                .filter(reserva -> reserva.getStatus() == StatusReserva.CONFIRMADA)
                .anyMatch(reserva -> checkIn.isBefore(reserva.getDataCheckOut())
                        && checkOut.isAfter(reserva.getDataCheckIn()));

        if (isOverlapping) {
            throw new RuntimeException("A cabana já está reservada nesse período.");
        }

        double preco = cabana.getPreco();
        long dias = ChronoUnit.DAYS.between(checkIn, checkOut);

        if (dias <= 0) {
            throw new RuntimeException("O período de estadia deve ser de pelo menos 1 dia");
        }

        double precoTotal = preco * dias;

        Reserva newReserva = ReservaMapper.toEntity(reservaRequest, cabana, usuario, precoTotal);

        reservaRepository.save(newReserva);

        return ReservaMapper.toDTO(newReserva);

    }

    @Override
    public ReservaResponseDTO updateReserva(Long id, ReservaRequestDTO reservaRequest) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Usuario currentUser = (Usuario) authentication.getPrincipal();

        Reserva reservaExistente = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva com ID " + id + " não encontrada"));

        if (reservaExistente.getStatus() != StatusReserva.CONFIRMADA) {
            throw new RuntimeException("Somente reservas confirmadas podem ser atualizadas.");
        }

        if (!currentUser.getRole().equals(Role.ADMIN) &&
                !reservaExistente.getUsuario().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Acesso negado");
        }

        LocalDate hoje = LocalDate.now();
        if (!hoje.isBefore(reservaExistente.getDataCheckIn().minusDays(3))) {
            throw new RuntimeException("Reservas só podem ser atualizadas até 3 dias antes do check-in.");
        }

        // validar novas datas ou manter as antigas
        LocalDate novoCheckIn = reservaRequest.dataCheckIn() != null ? reservaRequest.dataCheckIn()
                : reservaExistente.getDataCheckIn();
        LocalDate novoCheckOut = reservaRequest.dataCheckOut() != null ? reservaRequest.dataCheckOut()
                : reservaExistente.getDataCheckOut();

        // valida se checkOut depois do checkIn
        if (!novoCheckOut.isAfter(novoCheckIn)) {
            throw new RuntimeException("Data de check-out deve ser posterior ao check-in");
        }

        // verifica se tem conflito com alguma reserva confirmada existente
        if (reservaRequest.dataCheckIn() != null || reservaRequest.dataCheckOut() != null) {
            boolean temConflito = reservaRepository.findByCabanaId(reservaExistente.getCabana().getId())
                    .stream()
                    .filter(r -> r.getStatus() == StatusReserva.CONFIRMADA)
                    .filter(r -> !r.getId().equals(id)) // nao considera ela mesma
                    .anyMatch(r -> novoCheckIn.isBefore(r.getDataCheckOut()) &&
                            novoCheckOut.isAfter(r.getDataCheckIn()));

            if (temConflito) {
                throw new RuntimeException("As novas datas conflitam com outra reserva existente");
            }
        }

        // atualiza os campos
        if (reservaRequest.dataCheckIn() != null) {
            reservaExistente.setDataCheckIn(reservaRequest.dataCheckIn());
        }
        if (reservaRequest.dataCheckOut() != null) {
            reservaExistente.setDataCheckOut(reservaRequest.dataCheckOut());
        }

        // recalcula o preco total
        long dias = ChronoUnit.DAYS.between(reservaExistente.getDataCheckIn(), reservaExistente.getDataCheckOut());
        if (dias <= 0) {
            throw new RuntimeException("O período de estadia deve ser de pelo menos 1 dia");
        }
        double precoTotal = reservaExistente.getCabana().getPreco() * dias;
        reservaExistente.setPrecoTotal(precoTotal);

        reservaRepository.save(reservaExistente);
        return ReservaMapper.toDTO(reservaExistente);
    }

    @Override
    public ReservaResponseDTO cancelReserva(Long id) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Usuario currentUser = (Usuario) authentication.getPrincipal();

        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva com ID " + id + " não encontrada"));

        if (!currentUser.getRole().equals(Role.ADMIN) &&
                !reserva.getUsuario().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Acesso negado");
        }

        if (reserva.getStatus() == StatusReserva.CANCELADA) {
            throw new RuntimeException("A reserva já está cancelada.");
        }

        reserva.setStatus(StatusReserva.CANCELADA);
        reservaRepository.save(reserva);

        return ReservaMapper.toDTO(reserva);
    }

    @Override
    public void deleteReserva(Long id) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Usuario currentUser = (Usuario) authentication.getPrincipal();

        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva com ID " + id + " não encontrada"));

        if (!currentUser.getRole().equals(Role.ADMIN) &&
                !reserva.getUsuario().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Acesso negado");
        }

        reservaRepository.delete(reserva);
    }

}
