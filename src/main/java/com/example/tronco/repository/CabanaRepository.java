package com.example.tronco.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

import com.example.tronco.entity.Cabana;
import com.example.tronco.entity.StatusReserva;
import com.example.tronco.entity.Usuario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CabanaRepository extends JpaRepository<Cabana, Long> {

    boolean existsByNome(String nome);
    Optional<Cabana> findByNome(String nome);
    
    boolean existsByNomeAndProprietario(String nome, Usuario proprietario);
    boolean existsByProprietarioId(Long usuarioId);
    List<Cabana> findByProprietarioId(Long usuarioId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Cabana c where c.id = :id")
    Optional<Cabana> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select c from Cabana c
            where not exists (
                select r.id from Reserva r
                where r.cabana = c
                  and r.status = :status
                  and r.dataCheckIn < :dataFim
                  and r.dataCheckOut > :dataInicio
            )
            """)
    List<Cabana> findAvailableBetween(
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim,
            @Param("status") StatusReserva status);
    
    List<Cabana> findByNomeContainingIgnoreCase(String nome);
    List<Cabana> findByCidadeContainingIgnoreCase(String cidade);
    List<Cabana> findByEstadoContainingIgnoreCase(String estado);

    
}
