package com.example.tronco.security;

import com.example.tronco.entity.Usuario;
import com.example.tronco.repository.UsuarioRepository;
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

@Component
public class SecurityFilter extends OncePerRequestFilter {
    
    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    public SecurityFilter(TokenService tokenService, UsuarioRepository usuarioRepository) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String token = this.getToken(request);

        if (token != null) {
            try {

                String emailLogin = tokenService.validateToken(token);
                if (emailLogin == null) {
                    throw new RuntimeException("Token Inválido ou Expirado");
                }
        
                Usuario usuario = usuarioRepository.findByEmail(emailLogin)
                        .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
                
                String usuarioRole = usuario.getRole().name();
                logger.info("Usuario role: " + usuarioRole);
        
                var authorities = Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + usuarioRole)
                );
        
                var authentication = new UsernamePasswordAuthenticationToken(usuario, null, authorities); // usuario auntenticado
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
        
        // Continua o filtro de segurança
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