package com.example.tronco.dto;

import com.example.tronco.entity.NivelAcesso;



public record CabanaResponseDTO(
    Long id, 
    String nome, 
    String descricao, 
    String imagemUrl, 
    double area, 
    double preco, 
    String cidade, 
    String estado, 
    NivelAcesso nivelAcesso, 
    Long proprietarioId, 
    String proprietarioNome) {}