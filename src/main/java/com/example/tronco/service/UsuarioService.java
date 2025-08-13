package com.example.tronco.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import com.example.tronco.dto.UsuarioDTO;
import com.example.tronco.entity.Usuario;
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
    public List<Usuario> getAllUsers() {
        return usuarioRepository.findAll();        
    }

    @Override
    public Usuario getUserById(Long id) {
        return usuarioRepository.findById(id)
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
    public Usuario updateUser(Long id, UsuarioDTO usuarioDTO) {
        Usuario usuarioExistente = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + id));
        
        if (usuarioDTO.nome() != null) {
            usuarioExistente.setNome(usuarioDTO.nome());
        }
        
        if (usuarioDTO.email() != null) {
            usuarioExistente.setEmail(usuarioDTO.email());
        }
        
        if (usuarioDTO.senha() != null) {
            // criptografa a senha antes de salvar
            usuarioExistente.setSenha(passwordEncoder.encode(usuarioDTO.senha()));
        }
        
        return usuarioRepository.save(usuarioExistente);
    }

    @Override
    public void deleteUser(Long id) {
        usuarioRepository.deleteById(id);
    }
    
}
