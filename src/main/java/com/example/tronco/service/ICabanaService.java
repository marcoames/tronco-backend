package com.example.tronco.service;

import java.time.LocalDate;
import java.util.List;

import com.example.tronco.dto.CabanaRequestDTO;
import com.example.tronco.dto.CabanaResponseDTO;

public interface ICabanaService {

    List<CabanaResponseDTO> getAllCabanas();    
    CabanaResponseDTO createCabana(CabanaRequestDTO cabanaRequest);
    CabanaResponseDTO updateCabana(Long id, CabanaRequestDTO cabanaRequest);
    void deleteCabana(Long id);

    CabanaResponseDTO getCabanaById(Long id);
    
    List<CabanaResponseDTO> getCabanasByNome(String nome);
    List<CabanaResponseDTO> getCabanasByCidade(String cidade);
    List<CabanaResponseDTO> getCabanasByEstado(String estado);
    List<CabanaResponseDTO> getCabanasByUsuarioId(Long usuarioId);
    List<CabanaResponseDTO> getAvailableCabanas(LocalDate dataInicio, LocalDate dataFim);
    
}
