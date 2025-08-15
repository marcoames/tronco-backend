package com.example.tronco.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.tronco.dto.LoginRequestDTO;
import com.example.tronco.dto.LoginResponseDTO;
import com.example.tronco.dto.RegisterRequestDTO;
import com.example.tronco.dto.RegisterResponseDTO;
import com.example.tronco.entity.Usuario;
import com.example.tronco.entity.Role; 
import com.example.tronco.security.TokenService;


@Service
public class AuthService implements IAuthService {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioService usuarioService, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO loginRequest) {

        // busca o usuario pelo email, se nao encontra o userservice ja lanca a excecao
        Usuario user = usuarioService.getUserByEmail(loginRequest.email());

        if (!passwordEncoder.matches(loginRequest.senha(), user.getSenha())) {
            throw new RuntimeException("Credenciais inválidas para o usuário: " + loginRequest.email());
        }

        // gera o token jwt para o usuario autenticado
        String token = tokenService.generateToken(user);

        return new LoginResponseDTO(user.getId(), user.getNome(), user.getEmail(), user.getRole().toString(), token);
    }
    
    @Override
    public RegisterResponseDTO register(RegisterRequestDTO registerRequest) {
        
        Usuario newUser = new Usuario();
        newUser.setNome(registerRequest.nome());
        newUser.setEmail(registerRequest.email());
        newUser.setSenha(passwordEncoder.encode(registerRequest.senha()));
        newUser.setRole(Role.USER);

        // salva o usuario usando o UsuarioService, que verifica se o email ja existe
        Usuario savedUser = usuarioService.createUser(newUser);

        return new RegisterResponseDTO(savedUser.getEmail() + " cadastrado com sucesso");
    }

}


