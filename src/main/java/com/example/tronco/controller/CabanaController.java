package com.example.tronco.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.validation.Valid;

import com.example.tronco.dto.ErrorResponse;
import com.example.tronco.dto.CabanaRequestDTO;
import com.example.tronco.dto.CabanaResponseDTO;
import com.example.tronco.service.ICabanaService;
import com.example.tronco.service.ImageStorageException;
import com.example.tronco.service.ResourceConflictException;

import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/cabanas")
@Tag(name = "Cabanas", description = "Consulta e gerenciamento de cabanas")
public class CabanaController {

    private final ICabanaService cabanaService;

    public CabanaController(ICabanaService cabanaService) {
        this.cabanaService = cabanaService;
    }

    @GetMapping()
    public ResponseEntity<?> getAllCabanas() {
        try {
            List<CabanaResponseDTO> cabanas = cabanaService.getAllCabanas();
            return new ResponseEntity<>(cabanas, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCabanasById(@PathVariable Long id) {
        try {
            CabanaResponseDTO cabana = cabanaService.getCabanaById(id);
            return new ResponseEntity<>(cabana, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchCabanas(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String cidade,
            @RequestParam(required = false) String estado) {
        try {
            List<CabanaResponseDTO> cabanas;

            if (nome != null && !nome.trim().isEmpty()) {
                cabanas = cabanaService.getCabanasByNome(nome.trim());
            } else if (cidade != null && !cidade.trim().isEmpty()) {
                cabanas = cabanaService.getCabanasByCidade(cidade.trim());
            } else if (estado != null && !estado.trim().isEmpty()) {
                cabanas = cabanaService.getCabanasByEstado(estado.trim());
            } else {
                cabanas = cabanaService.getAllCabanas();
            }

            return new ResponseEntity<>(cabanas, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/available")
    public ResponseEntity<?> getAvailableCabanas(@RequestParam LocalDate dataInicio, @RequestParam LocalDate dataFim) {
        try {
            List<CabanaResponseDTO> cabanas = cabanaService.getAvailableCabanas(dataInicio, dataFim);
            return new ResponseEntity<>(cabanas, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/usuario/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> getCabanasByUsuarioId(@PathVariable Long id) {
        try {
            List<CabanaResponseDTO> cabanas = cabanaService.getCabanasByUsuarioId(id);
            return new ResponseEntity<>(cabanas, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> createCabana(@Valid @ModelAttribute CabanaRequestDTO cabinRequest) {
        try {
            CabanaResponseDTO cabinResponse = cabanaService.createCabana(cabinRequest);
            return new ResponseEntity<>(cabinResponse, HttpStatus.CREATED);
        } catch (ResourceConflictException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.CONFLICT);
        } catch (DataIntegrityViolationException e) {
            return new ResponseEntity<>(new ErrorResponse("A cabana conflita com dados existentes."),
                    HttpStatus.CONFLICT);
        } catch (ImageStorageException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> updateCabana(
            @PathVariable Long id,
            @Valid @ModelAttribute CabanaRequestDTO cabanaRequestDTO) {
        try {
            CabanaResponseDTO updatedCabana = cabanaService.updateCabana(id, cabanaRequestDTO);
            return new ResponseEntity<>(updatedCabana, HttpStatus.OK);
        } catch (AccessDeniedException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.FORBIDDEN);
        } catch (ResourceConflictException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.CONFLICT);
        } catch (DataIntegrityViolationException e) {
            return new ResponseEntity<>(new ErrorResponse("A cabana conflita com dados existentes."),
                    HttpStatus.CONFLICT);
        } catch (ImageStorageException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> deleteCabana(@PathVariable Long id) {
        try {
            cabanaService.deleteCabana(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (AccessDeniedException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.FORBIDDEN);
        } catch (ResourceConflictException | DataIntegrityViolationException e) {
            return new ResponseEntity<>(new ErrorResponse("A cabana possui registros relacionados e não pode ser excluída."),
                    HttpStatus.CONFLICT);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

}
