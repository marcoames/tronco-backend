package com.example.tronco.mapper;

import com.example.tronco.dto.UsuarioRequestDTO;
import com.example.tronco.dto.UsuarioResponseDTO;
import com.example.tronco.entity.Role;
import com.example.tronco.entity.Usuario;

public class UsuarioMapper {
    
    public static UsuarioResponseDTO toDTO(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        return new UsuarioResponseDTO(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getRole().name()
        );
    }
    
    public static Usuario toEntity(UsuarioRequestDTO usuarioDTO) {
        if (usuarioDTO == null) {
            return null;
        }
        Usuario usuario = new Usuario();
        usuario.setNome(usuarioDTO.nome());
        usuario.setEmail(usuarioDTO.email());
        usuario.setSenha(usuarioDTO.senha());
        usuario.setRole(Role.USER);
        return usuario;
    }
}