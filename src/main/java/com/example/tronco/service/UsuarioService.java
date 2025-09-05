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
import com.example.tronco.repository.UsuarioRepository;

@Service
public class UsuarioService implements IUsuarioService{
    

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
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
        return usuarioRepository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    @Override
    public Usuario createUser(Usuario user) {
        if (usuarioRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Usuário já existe com email: " + user.getEmail());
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
            // verifica se email ja existe por outro usuario
            if (usuarioRepository.existsByEmail(usuarioDTO.email()) && 
                !usuarioExistente.getEmail().equals(usuarioDTO.email())) {
                throw new RuntimeException("Email já está em uso: " + usuarioDTO.email());
            }
            usuarioExistente.setEmail(usuarioDTO.email());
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
            // verifica se email ja existe por outro usuario
            if (usuarioRepository.existsByEmail(usuarioDTO.email()) && 
                !usuario.getEmail().equals(usuarioDTO.email())) {
                throw new RuntimeException("Email já está em uso: " + usuarioDTO.email());
            }
            usuario.setEmail(usuarioDTO.email());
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
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuário não encontrado com ID: " + id);
        }
        usuarioRepository.deleteById(id);
    }

}
