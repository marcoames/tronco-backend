package com.example.tronco.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

import com.example.tronco.entity.Cabana;
import com.example.tronco.entity.Usuario;

public interface CabanaRepository extends JpaRepository<Cabana, Long> {

    boolean existsByNome(String nome);
    Optional<Cabana> findByNome(String nome);
    
    boolean existsByNomeAndProprietario(String nome, Usuario proprietario);
    List<Cabana> findByProprietarioId(Long usuarioId);
    
    List<Cabana> findByNomeContainingIgnoreCase(String nome);
    List<Cabana> findByCidadeContainingIgnoreCase(String cidade);
    List<Cabana> findByEstadoContainingIgnoreCase(String estado);

    
}
