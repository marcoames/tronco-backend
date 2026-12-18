package com.example.tronco.dto;

import java.math.BigDecimal;

public record CabanaResponseDTO(
    Long id, 
    String nome, 
    String descricao, 
    String imagemUrl, 
    Integer capacidade,
    Double area, 
    BigDecimal preco,
    String cidade, 
    String estado, 
    String nivelAcesso, 
    Long proprietarioId, 
    String proprietarioNome) {}