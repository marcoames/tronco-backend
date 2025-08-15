package com.example.tronco.service;

import java.util.List;

import com.example.tronco.dto.UsuarioRequestDTO;
import com.example.tronco.dto.UsuarioResponseDTO;
import com.example.tronco.entity.Usuario;


public interface IUsuarioService {

    UsuarioResponseDTO getProfile();

    List<UsuarioResponseDTO> getAllUsers();

    UsuarioResponseDTO getUserById(Long id);

    Usuario getUserByEmail(String email); // nao usado no controller, apenas em outros serviços
    
    Usuario createUser(Usuario user);

    UsuarioResponseDTO updateUser(Long id, UsuarioRequestDTO user);

    void deleteUser(Long id);
}
