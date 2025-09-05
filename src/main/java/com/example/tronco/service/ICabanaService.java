package com.example.tronco.service;

import java.util.List;

import com.example.tronco.dto.CabanaRequestDTO;
import com.example.tronco.dto.CabanaResponseDTO;

public interface ICabanaService {

    List<CabanaResponseDTO> getAllCabanas();    
    CabanaResponseDTO createCabana(CabanaRequestDTO cabanaRequest);
    CabanaResponseDTO updateCabana(Long id, CabanaRequestDTO cabanaRequest);
    void deleteCabana(Long id);

    CabanaResponseDTO getCabanaById(Long id);
    CabanaResponseDTO getCabanaByNome(String nome);
    
    List<CabanaResponseDTO> getCabanasByUsuarioId(Long usuarioId);
    List<CabanaResponseDTO> getAvailableCabanas(String dataInicio, String dataFim);
    
}
