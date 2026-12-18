package com.example.tronco.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservaResponseDTO(
    Long id,
    String status,
    String usuarioNome,
    String cabanaNome,
    LocalDate dataCheckIn,
    LocalDate dataCheckOut,
    BigDecimal precoTotal) {}
