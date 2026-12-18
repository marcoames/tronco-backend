package com.example.tronco.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.tronco.dto.CabanaRequestDTO;
import com.example.tronco.dto.CabanaResponseDTO;
import com.example.tronco.entity.Cabana;
import com.example.tronco.entity.NivelAcesso;
import com.example.tronco.entity.Role;
import com.example.tronco.entity.StatusReserva;
import com.example.tronco.entity.Usuario;
import com.example.tronco.mapper.CabanaMapper;
import com.example.tronco.repository.CabanaRepository;
import com.example.tronco.repository.ReservaRepository;

@Service
public class CabanaService implements ICabanaService {

    private final CabanaRepository cabanaRepository;
    private final ReservaRepository reservaRepository;
    private final CabanaImageStorageService imageStorageService;

    public CabanaService(
            CabanaRepository cabanaRepository,
            ReservaRepository reservaRepository,
            CabanaImageStorageService imageStorageService) {
        this.cabanaRepository = cabanaRepository;
        this.reservaRepository = reservaRepository;
        this.imageStorageService = imageStorageService;
    }

    @Override
    public List<CabanaResponseDTO> getAllCabanas() {
        return cabanaRepository.findAll()
                .stream()
                .map(CabanaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CabanaResponseDTO createCabana(CabanaRequestDTO cabanaRequest) {
        validateCreateRequest(cabanaRequest);

        // pega o user autenticado
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof Usuario)) {
            throw new RuntimeException("Usuário não encontrado no contexto de segurança");
        }
        Usuario usuario = (Usuario) principal;

        // verifica se o mesmo proprietario ja tem cabana com esse nome
        if (cabanaRepository.existsByNomeAndProprietario(cabanaRequest.nome(), usuario)) {
            throw new ResourceConflictException("Você já possui uma cabana com esse nome.");
        }

        String imageUrl = imageStorageService.store(cabanaRequest.imagem());
        try {
            Cabana newCabana = CabanaMapper.toEntity(cabanaRequest, imageUrl, usuario);
            return CabanaMapper.toDTO(cabanaRepository.save(newCabana));
        } catch (RuntimeException e) {
            imageStorageService.deleteManagedImage(imageUrl);
            throw e;
        }
    }

    @Override
    public CabanaResponseDTO updateCabana(Long id, CabanaRequestDTO cabanaRequest) {
        if (cabanaRequest == null) {
            throw new IllegalArgumentException("Os dados da cabana são obrigatórios.");
        }

        // pega o user autenticado
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof Usuario)) {
            throw new RuntimeException("Usuário não encontrado no contexto de segurança");
        }

        Usuario currentUser = (Usuario) principal;

        Cabana cabanaExistente = cabanaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cabana não encontrada com ID: " + id));

        if (!currentUser.getRole().equals(Role.ADMIN) &&
                !cabanaExistente.getProprietario().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Acesso negado");
        }

        String oldImageUrl = cabanaExistente.getImagemUrl();
        String newImageUrl = null;
        if (cabanaRequest.imagem() != null && !cabanaRequest.imagem().isEmpty()) {
            newImageUrl = imageStorageService.store(cabanaRequest.imagem());
        }

        try {
            if (cabanaRequest.nome() != null) {
                cabanaExistente.setNome(cabanaRequest.nome());
            }
            if (cabanaRequest.descricao() != null) {
                cabanaExistente.setDescricao(cabanaRequest.descricao());
            }
            if (cabanaRequest.capacidade() != null) {
                cabanaExistente.setCapacidade(cabanaRequest.capacidade());
            }
            if (cabanaRequest.area() != null) {
                cabanaExistente.setArea(cabanaRequest.area());
            }
            if (cabanaRequest.preco() != null) {
                cabanaExistente.setPreco(cabanaRequest.preco());
            }
            if (cabanaRequest.cidade() != null) {
                cabanaExistente.setCidade(cabanaRequest.cidade());
            }
            if (cabanaRequest.estado() != null) {
                cabanaExistente.setEstado(cabanaRequest.estado());
            }
            if (cabanaRequest.nivelAcesso() != null) {
                cabanaExistente.setNivelAcesso(
                        NivelAcesso.valueOf(cabanaRequest.nivelAcesso().toUpperCase(Locale.ROOT)));
            }
            if (newImageUrl != null) {
                cabanaExistente.setImagemUrl(newImageUrl);
            }

            Cabana updatedCabana = cabanaRepository.save(cabanaExistente);
            if (newImageUrl != null) {
                imageStorageService.deleteManagedImage(oldImageUrl);
            }
            return CabanaMapper.toDTO(updatedCabana);
        } catch (RuntimeException e) {
            if (newImageUrl != null) {
                imageStorageService.deleteManagedImage(newImageUrl);
            }
            throw e;
        }
    }

    @Override
    public void deleteCabana(Long id) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Usuario currentUser = (Usuario) authentication.getPrincipal();

        Cabana cabana = cabanaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cabana não encontrada com ID: " + id));

        if (!currentUser.getRole().equals(Role.ADMIN) &&
                !cabana.getProprietario().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Acesso negado");
        }

        if (reservaRepository.existsByCabanaId(id)) {
            throw new ResourceConflictException("A cabana possui reservas e não pode ser excluída.");
        }

        cabanaRepository.delete(cabana);
        imageStorageService.deleteManagedImage(cabana.getImagemUrl());
    }

    @Override
    public CabanaResponseDTO getCabanaById(Long id) {
        return cabanaRepository.findById(id)
                .map(CabanaMapper::toDTO)
                .orElseThrow(() -> new RuntimeException("Cabana não encontrada com ID: " + id));
    }

    @Override
    public List<CabanaResponseDTO> getCabanasByNome(String nome) {
        List<Cabana> cabanas = cabanaRepository.findByNomeContainingIgnoreCase(nome);

        if (cabanas.isEmpty()) {
            throw new RuntimeException("Nenhuma cabana encontrada com nome contendo: " + nome);
        }

        return cabanas.stream()
                .map(CabanaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CabanaResponseDTO> getCabanasByCidade(String cidade) {
        List<Cabana> cabanas = cabanaRepository.findByCidadeContainingIgnoreCase(cidade);

        if (cabanas.isEmpty()) {
            throw new RuntimeException("Nenhuma cabana encontrada na cidade: " + cidade);
        }

        return cabanas.stream()
                .map(CabanaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CabanaResponseDTO> getCabanasByEstado(String estado) {
        List<Cabana> cabanas = cabanaRepository.findByEstadoContainingIgnoreCase(estado);

        if (cabanas.isEmpty()) {
            throw new RuntimeException("Nenhuma cabana encontrada no estado: " + estado);
        }

        return cabanas.stream()
                .map(CabanaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CabanaResponseDTO> getCabanasByUsuarioId(Long usuarioId) {
        return cabanaRepository.findByProprietarioId(usuarioId)
                .stream()
                .map(CabanaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CabanaResponseDTO> getAvailableCabanas(LocalDate dataCheckIn, LocalDate dataCheckOut) {
        if (dataCheckIn == null || dataCheckOut == null) {
            throw new IllegalArgumentException("As datas de início e fim são obrigatórias.");
        }
        if (!dataCheckOut.isAfter(dataCheckIn)) {
            throw new IllegalArgumentException("Data de check-out deve ser posterior ao check-in.");
        }

        return cabanaRepository.findAvailableBetween(dataCheckIn, dataCheckOut, StatusReserva.CONFIRMADA)
                .stream()
                .map(CabanaMapper::toDTO)
                .collect(Collectors.toList());
    }

    private void validateCreateRequest(CabanaRequestDTO request) {
        if (request == null
                || request.nome() == null || request.nome().isBlank()
                || request.descricao() == null || request.descricao().isBlank()
                || request.capacidade() == null
                || request.area() == null
                || request.preco() == null
                || request.cidade() == null || request.cidade().isBlank()
                || request.estado() == null || request.estado().isBlank()
                || request.nivelAcesso() == null || request.nivelAcesso().isBlank()) {
            throw new IllegalArgumentException("Todos os campos da cabana são obrigatórios.");
        }
        if (request.capacidade() <= 0
                || request.area() <= 0
                || request.preco().signum() <= 0) {
            throw new IllegalArgumentException("Capacidade, área e preço devem ser maiores que zero.");
        }
        try {
            NivelAcesso.valueOf(request.nivelAcesso().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Nível de acesso inválido.", e);
        }
    }

}
