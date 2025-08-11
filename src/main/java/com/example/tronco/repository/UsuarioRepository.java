package com.example.tronco.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import com.example.tronco.entity.Usuario;


public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);
    void deleteByEmail(String email);
    boolean existsByEmail(String email);
    
}