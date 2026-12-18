package com.example.tronco.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO(
        @NotBlank @Size(max = 255) String nome,
        @Email @Size(min = 1, max = 254) String email,
        @Size(min = 8, max = 72) String senha) {}
