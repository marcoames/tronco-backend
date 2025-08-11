package com.example.tronco.service;

import com.example.tronco.entity.Usuario;

import java.util.List;

public interface IUsuarioService {
    List<Usuario> getAllUsers();

    Usuario getUserById(Long id);

    Usuario getUserByEmail(String email);

    // implementado em register user em authservice
    //User createUser(User user);

    Usuario updateUser(Long id, Usuario user);

    void deleteUser(Long id);
}
