package com.example.tronco.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Positive;

public record ReservaRequestDTO(
        @Positive Long cabanaId,
        LocalDate dataCheckIn,
        LocalDate dataCheckOut) {}
