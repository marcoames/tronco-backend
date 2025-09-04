package com.example.tronco.dto;

import org.springframework.web.multipart.MultipartFile;

// incluir proprietarioId?
public record CabanaRequestDTO(
    String nome, 
    String descricao, 
    MultipartFile imagem, 
    Integer capacidade,
    Double area, 
    Double preco, 
    String cidade, 
    String estado, 
    String nivelAcesso) {}