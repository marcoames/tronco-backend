package com.example.tronco.mapper;

import java.math.BigDecimal;

import com.example.tronco.dto.ReservaRequestDTO;
import com.example.tronco.dto.ReservaResponseDTO;
import com.example.tronco.entity.Cabana;
import com.example.tronco.entity.Reserva;
import com.example.tronco.entity.StatusReserva;
import com.example.tronco.entity.Usuario;

public class ReservaMapper {
    public static ReservaResponseDTO toDTO(Reserva reserva) {
        if (reserva == null) {
            return null;
        }
        return new ReservaResponseDTO(
                reserva.getId(),
                reserva.getStatus().name(),
                reserva.getUsuario().getNome(),
                reserva.getCabana().getNome(),
                reserva.getDataCheckIn(),
                reserva.getDataCheckOut(),
                reserva.getPrecoTotal()

        );
    }

    public static Reserva toEntity(ReservaRequestDTO reservaDTO, Cabana cabana, Usuario usuario, BigDecimal precoTotal) {

        if (reservaDTO == null) {
            return null;
        }

        Reserva reserva = new Reserva();
        reserva.setStatus(StatusReserva.CONFIRMADA);
        reserva.setUsuario(usuario);
        reserva.setCabana(cabana);
        reserva.setDataCheckIn(reservaDTO.dataCheckIn());
        reserva.setDataCheckOut(reservaDTO.dataCheckOut());
        reserva.setPrecoTotal(precoTotal);
        return reserva;
    }
}
