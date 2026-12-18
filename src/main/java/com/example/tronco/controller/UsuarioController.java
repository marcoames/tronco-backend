package com.example.tronco.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import jakarta.validation.Valid;

import com.example.tronco.dto.ErrorResponse;
import com.example.tronco.dto.UsuarioRequestDTO;
import com.example.tronco.dto.UsuarioResponseDTO;
import com.example.tronco.service.IUsuarioService;
import com.example.tronco.service.ResourceConflictException;

import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;


@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuários", description = "Consulta e gerenciamento de usuários")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {
    
    private final IUsuarioService usuarioService;

    public UsuarioController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping()
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<UsuarioResponseDTO> usuarios = usuarioService.getAllUsers();
            return new ResponseEntity<>(usuarios, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            UsuarioResponseDTO usuario = usuarioService.getUserById(id);
            return new ResponseEntity<>(usuario, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        try {
            UsuarioResponseDTO profile = usuarioService.getProfile();
            return new ResponseEntity<>(profile, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    public ResponseEntity<?> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequestDTO usuarioDTO) {
        try {
            UsuarioResponseDTO updatedUser = usuarioService.updateUser(id, usuarioDTO);
            return new ResponseEntity<>(updatedUser, HttpStatus.OK);
        } catch (ResourceConflictException | DataIntegrityViolationException e) {
            return new ResponseEntity<>(new ErrorResponse("Este email já está em uso."), HttpStatus.CONFLICT);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            usuarioService.deleteUser(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // sem body para delete com sucesso
        } catch (ResourceConflictException | DataIntegrityViolationException e) {
            return new ResponseEntity<>(new ErrorResponse("O usuário possui registros relacionados e não pode ser excluído."),
                    HttpStatus.CONFLICT);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.NOT_FOUND);
        }
    }
    
}
