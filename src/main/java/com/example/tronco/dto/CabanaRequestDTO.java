package com.example.tronco.dto;

import org.springframework.web.multipart.MultipartFile;

import com.example.tronco.entity.NivelAcesso;

// incluir proprietarioId?
public record CabanaRequestDTO(
    String nome, 
    String descricao, 
    MultipartFile imagem, 
    double area, 
    double preco, 
    String cidade, 
    String estado, 
    NivelAcesso nivelAcesso) {}