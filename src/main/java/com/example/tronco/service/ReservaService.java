package com.example.tronco.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.tronco.entity.Reserva;
import com.example.tronco.entity.Usuario;
import com.example.tronco.entity.Cabana;
import com.example.tronco.dto.ReservaRequestDTO;
import com.example.tronco.dto.ReservaResponseDTO;
import com.example.tronco.mapper.ReservaMapper;
import com.example.tronco.repository.ReservaRepository;

@Service
public class ReservaService {
    private final ReservaRepository reservaRepository;
    private final CabanaService cabanaService;

    public ReservaService(ReservaRepository reservaRepository, CabanaService cabanaService) {
        this.reservaRepository = reservaRepository;
        this.cabanaService = cabanaService;
    }


    //@Override
    public List<ReservaResponseDTO> getAllReservas() {
        return reservaRepository.findAll()
        .stream()
        .map(ReservaMapper::toDTO)
        .collect(Collectors.toList());
    }


    //@Override
    public ReservaResponseDTO createReserva(ReservaRequestDTO reservaRequest) {

        // pega o user autenticado
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof Usuario)) {
            throw new RuntimeException("Usuário não encontrado no contexto de segurança");
        }
        Usuario usuario = (Usuario) principal;
        
        // pega a cabana usando o cabanaId do request
        Cabana cabana = cabanaService.getCabanaEntityById(reservaRequest.cabanaId());

        LocalDate checkIn = reservaRequest.dataCheckin();
        LocalDate checkOut = reservaRequest.dataCheckout();

        // verifica se tem conflito com alguma reserva existente
        boolean isOverlapping = reservaRepository.findByCabanaId(reservaRequest.cabanaId()).stream()
            .anyMatch(reserva -> 
                (checkIn.isBefore(reserva.getDataCheckOut()) && checkOut.isAfter(reserva.getDataCheckIn()))
        );

        if (isOverlapping) {
            throw new RuntimeException("A cabana já está reservada nesse período.");
        }


        double preco = cabana.getPreco();
        long dias = ChronoUnit.DAYS.between(reservaRequest.dataCheckin(), reservaRequest.dataCheckout());
        double precoTotal = preco * dias;

        Reserva newReserva = ReservaMapper.toEntity(reservaRequest, cabana, usuario, precoTotal);
        
        reservaRepository.save(newReserva);

        return ReservaMapper.toDTO(newReserva);
        
    }

    //@Override
    public ReservaResponseDTO getReservaById(Long id) {
        Reserva reserva = reservaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Reserva com id " + id + " não encontrada"));
        
        return ReservaMapper.toDTO(reserva);
    }


    public List<ReservaResponseDTO> getReservasByUsuarioId(Long usuarioId) {
        List<Reserva> reservas = reservaRepository.findAll().stream()
            .filter(reserva -> reserva.getUsuario().getId().equals(usuarioId))
            .collect(Collectors.toList());
        if (reservas.isEmpty()) {
            throw new RuntimeException("Nenhuma reserva encontrada para o usuário com id " + usuarioId);
        }
        return reservas.stream()
            .map(ReservaMapper::toDTO)
            .collect(Collectors.toList());
    }

}

