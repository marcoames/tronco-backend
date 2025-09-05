package com.example.tronco.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.tronco.dto.CabanaRequestDTO;
import com.example.tronco.dto.CabanaResponseDTO;
import com.example.tronco.entity.Cabana;
import com.example.tronco.entity.Usuario;
import com.example.tronco.mapper.CabanaMapper;
import com.example.tronco.repository.CabanaRepository;

@Service
public class CabanaService implements ICabanaService {

    private final CabanaRepository cabanaRepository;

    public CabanaService(CabanaRepository cabanaRepository) {
        this.cabanaRepository = cabanaRepository;
    }
    
    public List<CabanaResponseDTO> getAllCabanas() {
        return cabanaRepository.findAll()
        .stream()
        .map(CabanaMapper::toDTO)
        .collect(Collectors.toList());
    }

    @Override
    public CabanaResponseDTO createCabana(CabanaRequestDTO cabanaRequest) throws IOException {

        // pega o user autenticado
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof Usuario)) {
            throw new RuntimeException("Usuário não encontrado no contexto de segurança");
        }
        Usuario usuario = (Usuario) principal;

        // verifica se o mesmo proprietario ja tem cabana com esse nome
        if (cabanaRepository.existsByNomeAndProprietario(cabanaRequest.nome(), usuario)) {
            throw new RuntimeException("Você já possui uma cabana com o nome: " + cabanaRequest.nome());
        }

        // salva a imagem no servidor na pasta uploads/images
        String fileName = UUID.randomUUID() + "_" + cabanaRequest.imagem().getOriginalFilename();
        Path imagePath = Paths.get("uploads/images/" + fileName);
        Files.createDirectories(imagePath.getParent()); // cria a pasta se nao existir
        Files.copy(cabanaRequest.imagem().getInputStream(), imagePath);

        String imageUrl = "images/" + fileName;
        
        Cabana newCabana = CabanaMapper.toEntity(cabanaRequest, imageUrl, usuario);
        
        cabanaRepository.save(newCabana);

        return CabanaMapper.toDTO(newCabana);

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
