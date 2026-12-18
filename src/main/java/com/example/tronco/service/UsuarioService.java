package com.example.tronco.service;

import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.stream.Collectors;

import com.example.tronco.dto.UsuarioRequestDTO;
import com.example.tronco.dto.UsuarioResponseDTO;
import com.example.tronco.entity.Usuario;
import com.example.tronco.mapper.UsuarioMapper;
import com.example.tronco.repository.CabanaRepository;
import com.example.tronco.repository.ReservaRepository;
import com.example.tronco.repository.UsuarioRepository;
import java.util.Locale;

@Service
public class UsuarioService implements IUsuarioService{
    

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final CabanaRepository cabanaRepository;
    private final ReservaRepository reservaRepository;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            CabanaRepository cabanaRepository,
            ReservaRepository reservaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.cabanaRepository = cabanaRepository;
        this.reservaRepository = reservaRepository;
    }


    @Override
    public UsuarioResponseDTO getProfile(){
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuário não autenticado");
        }
        
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof Usuario)) {
            throw new RuntimeException("Usuário não encontrado no contexto de segurança");
        }
        Usuario usuario = (Usuario) principal;
        
        return UsuarioMapper.toDTO(usuario);
    }

    @Override
    public List<UsuarioResponseDTO> getAllUsers() {
        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public UsuarioResponseDTO getUserById(Long id) {
        return usuarioRepository.findById(id)
        .map(UsuarioMapper::toDTO)
        .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    @Override
    public Usuario getUserByEmail(String email) {
        return usuarioRepository.findByEmail(normalizeEmail(email))
        .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    @Override
    public Usuario createUser(Usuario user) {
        user.setEmail(normalizeEmail(user.getEmail()));
        if (usuarioRepository.existsByEmail(user.getEmail())) {
            throw new ResourceConflictException("Já existe uma conta com este email.");
        }
        return usuarioRepository.save(user);
    }
    
    @Override
    public UsuarioResponseDTO updateUser(Long id, UsuarioRequestDTO usuarioDTO) {
        Usuario usuarioExistente = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + id));
        
        if (usuarioDTO.nome() != null) {
            usuarioExistente.setNome(usuarioDTO.nome());
        }
        
        if (usuarioDTO.email() != null) {
            String email = normalizeEmail(usuarioDTO.email());
            // verifica se email ja existe por outro usuario
            if (usuarioRepository.existsByEmail(email) &&
                    !normalizeEmail(usuarioExistente.getEmail()).equals(email)) {
                throw new ResourceConflictException("Este email já está em uso.");
            }
            usuarioExistente.setEmail(email);
        }
        
        if (usuarioDTO.senha() != null) {
            // criptografa a senha antes de salvar
            usuarioExistente.setSenha(passwordEncoder.encode(usuarioDTO.senha()));
        }
        
        Usuario updatedUsuario = usuarioRepository.save(usuarioExistente);
        return UsuarioMapper.toDTO(updatedUsuario);
    }


    public UsuarioResponseDTO updateProfile(UsuarioRequestDTO usuarioDTO) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuário não autenticado");
        }
        
        Usuario usuario = (Usuario) authentication.getPrincipal();
        
        if (usuarioDTO.nome() != null) {
            usuario.setNome(usuarioDTO.nome());
        }
        
        if (usuarioDTO.email() != null) {
            String email = normalizeEmail(usuarioDTO.email());
            // verifica se email ja existe por outro usuario
            if (usuarioRepository.existsByEmail(email) &&
                    !normalizeEmail(usuario.getEmail()).equals(email)) {
                throw new ResourceConflictException("Este email já está em uso.");
            }
            usuario.setEmail(email);
        }
        
        if (usuarioDTO.senha() != null) {
            // criptografa a senha antes de salvar
            usuario.setSenha(passwordEncoder.encode(usuarioDTO.senha()));
        }
        
        Usuario updatedUsuario = usuarioRepository.save(usuario);
        return UsuarioMapper.toDTO(updatedUsuario);
    }

    @Override
    public void deleteUser(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + id));
        if (cabanaRepository.existsByProprietarioId(id) || reservaRepository.existsByUsuarioId(id)) {
            throw new ResourceConflictException("O usuário possui cabanas ou reservas e não pode ser excluído.");
        }
        usuarioRepository.delete(usuario);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

}
