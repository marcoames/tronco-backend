package com.example.tronco.dto;

public record CabanaResponseDTO(
    Long id, 
    String nome, 
    String descricao, 
    String imagemUrl, 
    Integer capacidade,
    Double area, 
    Double preco, 
    String cidade, 
    String estado, 
    String nivelAcesso, 
    Long proprietarioId, 
    String proprietarioNome) {}