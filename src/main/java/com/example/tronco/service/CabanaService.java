package com.example.tronco.service;

import java.util.List;

import com.example.tronco.dto.CabanaRequestDTO;
import com.example.tronco.dto.CabanaResponseDTO;
import com.example.tronco.repository.CabanaRepository;

public class CabanaService implements ICabanaService {

    public CabanaService(CabanaRepository cabanaRepository) {
    }
    
    public List<CabanaResponseDTO> getAllCabanas() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAllCabanas'");
    }

    @Override
    public CabanaResponseDTO createCabana(CabanaRequestDTO cabanaRequest) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createCabana'");
    }

    @Override
    public CabanaResponseDTO updateCabana(Long id, CabanaRequestDTO cabanaRequest) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateCabana'");
    }

    @Override
    public void deleteCabana() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteCabana'");
    }

    @Override
    public CabanaResponseDTO getCabanaById(Long id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getCabanaById'");
    }

    @Override
    public CabanaResponseDTO getCabanaByNome(String nome) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getCabanaByNome'");
    }

    @Override
    public List<CabanaResponseDTO> getCabanasByUsuarioId(Long usuarioId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getCabanasByUsuarioId'");
    }

    @Override
    public List<CabanaResponseDTO> getAvailableCabanas(String dataInicio, String dataFim) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAvailableCabanas'");
    }
}
