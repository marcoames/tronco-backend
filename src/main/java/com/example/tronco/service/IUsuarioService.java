package com.example.tronco.service;

import java.util.List;

import com.example.tronco.dto.UsuarioDTO;
import com.example.tronco.entity.Usuario;


public interface IUsuarioService {
    List<Usuario> getAllUsers();

    Usuario getUserById(Long id);

    Usuario getUserByEmail(String email);
    
    Usuario createUser(Usuario user);

    Usuario updateUser(Long id, UsuarioDTO user);

    void deleteUser(Long id);
}
