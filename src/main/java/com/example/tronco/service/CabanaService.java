package com.example.tronco.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.tronco.dto.CabanaRequestDTO;
import com.example.tronco.dto.CabanaResponseDTO;
import com.example.tronco.entity.Cabana;
import com.example.tronco.entity.NivelAcesso;
import com.example.tronco.entity.Reserva;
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

    public CabanaService(CabanaRepository cabanaRepository, ReservaRepository reservaRepository) {
        this.cabanaRepository = cabanaRepository;
        this.reservaRepository = reservaRepository;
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
        try {

            String originalFilename = cabanaRequest.imagem().getOriginalFilename();
            String fileName = UUID.randomUUID() + "_" + originalFilename;
            Path imagePath = Paths.get("uploads/images/" + fileName);
            Files.createDirectories(imagePath.getParent()); // cria a pasta se nao existir
            Files.copy(cabanaRequest.imagem().getInputStream(), imagePath);

            String imageUrl = "images/" + fileName;

            Cabana newCabana = CabanaMapper.toEntity(cabanaRequest, imageUrl, usuario);

            cabanaRepository.save(newCabana);

            return CabanaMapper.toDTO(newCabana);

        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar imagem no servidor: " + e.getMessage(), e);
        }
    }

    @Override
    public CabanaResponseDTO updateCabana(Long id, CabanaRequestDTO cabanaRequest) {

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

        // atualiza campos se fornecidos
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
            cabanaExistente.setNivelAcesso(NivelAcesso.valueOf(cabanaRequest.nivelAcesso().toUpperCase()));
        }

        // atualiza imagem se fornecida
        if (cabanaRequest.imagem() != null && !cabanaRequest.imagem().isEmpty()) {
            try {
                String originalFilename = cabanaRequest.imagem().getOriginalFilename();
                if (originalFilename != null && !originalFilename.trim().isEmpty()) {
                    String fileName = UUID.randomUUID() + "_" + originalFilename;
                    Path imagePath = Paths.get("uploads/images/" + fileName);
                    Files.createDirectories(imagePath.getParent());
                    Files.copy(cabanaRequest.imagem().getInputStream(), imagePath);

                    String imageUrl = "images/" + fileName;
                    cabanaExistente.setImagemUrl(imageUrl);
                }
            } catch (IOException e) { // captura e converte para RuntimeException
                throw new RuntimeException("Erro ao salvar imagem no servidor: " + e.getMessage(), e);
            }
        }

        Cabana updatedCabana = cabanaRepository.save(cabanaExistente);
        return CabanaMapper.toDTO(updatedCabana);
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

        cabanaRepository.deleteById(id);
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
    public List<CabanaResponseDTO> getAvailableCabanas(String dataInicio, String dataFim) {
        LocalDate dataCheckIn = LocalDate.parse(dataInicio);
        LocalDate dataCheckOut = LocalDate.parse(dataFim);

        if (!dataCheckOut.isAfter(dataCheckIn)) {
            throw new RuntimeException("Data de check-out deve ser posterior ao check-in");
        }

        List<Cabana> cabanasDisponiveis = cabanaRepository.findAll().stream()
                .filter(cabana -> {
                    List<Reserva> reservasConfirmadas = reservaRepository.findByCabanaId(cabana.getId())
                            .stream()
                            .filter(reserva -> reserva.getStatus() == StatusReserva.CONFIRMADA)
                            .collect(Collectors.toList());

                    return reservasConfirmadas.stream()
                            .noneMatch(reserva -> dataCheckIn.isBefore(reserva.getDataCheckOut()) &&
                                    dataCheckOut.isAfter(reserva.getDataCheckIn()));
                })
                .collect(Collectors.toList());

        return cabanasDisponiveis.stream()
                .map(CabanaMapper::toDTO)
                .collect(Collectors.toList());
    }

}
