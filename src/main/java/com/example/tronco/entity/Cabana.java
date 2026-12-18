package com.example.tronco.entity;

import java.math.BigDecimal;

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
    @Column(precision = 12, scale = 2)
    private BigDecimal preco;

    private String cidade;
    private String estado;

    @Enumerated(EnumType.STRING)
    private NivelAcesso nivelAcesso;

    @ManyToOne
    @JoinColumn(name = "proprietario_id", nullable = false)
    private Usuario proprietario;
}

