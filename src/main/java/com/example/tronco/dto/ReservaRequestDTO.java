package com.example.tronco.dto;

import java.time.LocalDate;

public record ReservaRequestDTO(Long cabanaId, LocalDate dataCheckin, LocalDate dataCheckout) {}
