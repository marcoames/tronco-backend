package com.example.tronco.service;

import java.util.List;

import com.example.tronco.dto.CabanaRequestDTO;
import com.example.tronco.dto.CabanaResponseDTO;
import com.example.tronco.entity.Cabana;

public interface ICabanaService {

    List<CabanaResponseDTO> getAllCabanas();    
    CabanaResponseDTO createCabana(CabanaRequestDTO cabanaRequest);
    CabanaResponseDTO updateCabana(Long id, CabanaRequestDTO cabanaRequest);
    void deleteCabana(Long id);

    CabanaResponseDTO getCabanaById(Long id);
    Cabana getCabanaEntityById(Long id); // usado em outros servicos
    
    List<CabanaResponseDTO> getCabanasByNome(String nome);
    List<CabanaResponseDTO> getCabanasByCidade(String cidade);
    List<CabanaResponseDTO> getCabanasByEstado(String estado);
    List<CabanaResponseDTO> getCabanasByUsuarioId(Long usuarioId);
    List<CabanaResponseDTO> getAvailableCabanas(String dataInicio, String dataFim);
    
}
