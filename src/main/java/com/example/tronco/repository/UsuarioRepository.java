package com.example.tronco.repository;

import com.example.tronco.entity.Usuario;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);
    void deleteByEmail(String email);
    void existsByEmail(String email);
    
}