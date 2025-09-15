package com.example.tronco.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import com.example.tronco.entity.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long>{
    List<Reserva> findByCabanaId(Long cabanaId);
} 
