package com.example.tronco.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cabanas")
public class Cabana {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String descricao;
    private String imagemUrl;
    
    private Integer capacidade;

    private Double area;
    private Double preco;

    private String cidade;
    private String estado;

    @Enumerated(EnumType.STRING)
    private NivelAcesso nivelAcesso;

    @ManyToOne
    @JoinColumn(name = "proprietario_id", nullable = false)
    private Usuario proprietario;
}

