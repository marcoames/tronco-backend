package com.example.tronco.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDate;

import com.example.tronco.entity.Reserva;
import com.example.tronco.entity.StatusReserva;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long>{
    List<Reserva> findByCabanaId(Long cabanaId);
    List<Reserva> findByUsuarioId(Long usuarioId);
    boolean existsByCabanaId(Long cabanaId);
    boolean existsByUsuarioId(Long usuarioId);

    @Query("""
            select r from Reserva r
            where r.cabana.id = :cabanaId
              and r.status = :status
              and r.dataCheckIn < :dataFim
              and r.dataCheckOut > :dataInicio
              and (:reservaId is null or r.id <> :reservaId)
            """)
    List<Reserva> findOverlappingReservations(
            @Param("cabanaId") Long cabanaId,
            @Param("status") StatusReserva status,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim,
            @Param("reservaId") Long reservaId);
} 
