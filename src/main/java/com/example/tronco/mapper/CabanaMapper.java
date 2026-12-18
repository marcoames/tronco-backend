package com.example.tronco.mapper;

import java.util.Locale;

import com.example.tronco.dto.CabanaRequestDTO;
import com.example.tronco.dto.CabanaResponseDTO;
import com.example.tronco.entity.Cabana;
import com.example.tronco.entity.NivelAcesso;
import com.example.tronco.entity.Usuario;

public class CabanaMapper {
    
    public static CabanaResponseDTO toDTO(Cabana cabana) {
        if (cabana == null) {
            return null;
        }
        return new CabanaResponseDTO(
            cabana.getId(),
            cabana.getNome(),
            cabana.getDescricao(),
            cabana.getImagemUrl(),
            cabana.getCapacidade(),
            cabana.getArea(),
            cabana.getPreco(),
            cabana.getCidade(),
            cabana.getEstado(),
            cabana.getNivelAcesso().name(),
            cabana.getProprietario().getId(),
            cabana.getProprietario().getNome()
        );   
    }

    public static Cabana toEntity(CabanaRequestDTO cabanaDTO, String imagemUrl, Usuario proprietario) {

        if (cabanaDTO == null) {
            return null;
        }

        Cabana cabana = new Cabana();
        cabana.setNome(cabanaDTO.nome());
        cabana.setDescricao(cabanaDTO.descricao());
        cabana.setImagemUrl(imagemUrl);
        cabana.setCapacidade(cabanaDTO.capacidade());
        cabana.setArea(cabanaDTO.area());
        cabana.setPreco(cabanaDTO.preco());
        cabana.setCidade(cabanaDTO.cidade());
        cabana.setEstado(cabanaDTO.estado());
        cabana.setNivelAcesso(NivelAcesso.valueOf(cabanaDTO.nivelAcesso().toUpperCase(Locale.ROOT)));
        cabana.setProprietario(proprietario);

        return cabana;
    }

}
