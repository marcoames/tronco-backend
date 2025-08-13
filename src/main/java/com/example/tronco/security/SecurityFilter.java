package com.example.tronco.security;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

import com.example.tronco.entity.Usuario;
import com.example.tronco.service.UsuarioService;

@Component
public class SecurityFilter extends OncePerRequestFilter {
    
    private final TokenService tokenService;
    private final UsuarioService usuarioService;

    public SecurityFilter(TokenService tokenService, UsuarioService usuarioService) {
        this.tokenService = tokenService;
        this.usuarioService = usuarioService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String token = this.getToken(request);

        if (token != null) {
            try {

                // obtem o email do token, se validateToken nao encontrar ele retorna null
                String emailLogin = tokenService.validateToken(token);
                if (emailLogin == null) {
                    throw new RuntimeException("Token Inválido ou Expirado");
                }
        
                // obtem o usuario, se nao encontrar o usuarioService lanca a excecao
                Usuario usuario = usuarioService.getUserByEmail(emailLogin);
                String usuarioRole = usuario.getRole().name();
        
                var authorities = Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + usuarioRole)
                );
        
                var authentication = new UsernamePasswordAuthenticationToken(usuario, null, authorities); // usuario auntenticado com o token
                SecurityContextHolder.getContext().setAuthentication(authentication);
        
            } catch (Exception e) {
                logger.error(e.getMessage());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
                response.getWriter().flush();
                return;
            }
        }
        
        // continua o filtro 
        filterChain.doFilter(request, response);
    }
        
    private String getToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        return authHeader.substring(7); // remove o prefixo "Bearer"
    }
}