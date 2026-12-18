package com.example.tronco.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public record CabanaRequestDTO(
    @NotBlank @Size(max = 255)
    String nome, 
    @NotBlank @Size(max = 255)
    String descricao, 
    MultipartFile imagem, 
    @Positive
    Integer capacidade,
    @Positive
    Double area, 
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    BigDecimal preco,
    @NotBlank @Size(max = 255)
    String cidade, 
    @NotBlank @Size(min = 2, max = 2)
    String estado, 
    @NotBlank @Pattern(regexp = "(?i)FACIL|MEDIO|DIFICIL")
    String nivelAcesso) {}