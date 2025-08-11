package com.example.tronco.service;

import com.example.tronco.dto.LoginRequestDTO;
import com.example.tronco.dto.LoginResponseDTO;
import com.example.tronco.dto.RegisterRequestDTO;
import com.example.tronco.dto.RegisterResponseDTO;

public interface IAuthService {

    LoginResponseDTO login(LoginRequestDTO loginRequest);
    RegisterResponseDTO register(RegisterRequestDTO registerRequest);

}
