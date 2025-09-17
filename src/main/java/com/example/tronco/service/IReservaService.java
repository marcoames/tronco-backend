package com.example.tronco.service;

import java.util.List;

import com.example.tronco.dto.ReservaRequestDTO;
import com.example.tronco.dto.ReservaResponseDTO;

public interface IReservaService {

    List<ReservaResponseDTO> getAllReservas();

    ReservaResponseDTO getReservaById(Long id);

    List<ReservaResponseDTO> getReservasByUsuarioId(Long usuarioId);

    List<ReservaResponseDTO> getReservasByCabanaId(Long cabanaId);

    ReservaResponseDTO createReserva(ReservaRequestDTO reservaRequest);

    ReservaResponseDTO updateReserva(Long id, ReservaRequestDTO reservaRequest);

    ReservaResponseDTO cancelReserva(Long id);
    
    void deleteReserva(Long id);

}
