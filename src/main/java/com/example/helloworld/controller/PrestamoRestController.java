
package com.example.helloworld.controller;

import com.example.helloworld.dto.PrestamoResponseDTO;
import com.example.helloworld.model.Prestamo;
import com.example.helloworld.repository.PrestamoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Controlador REST para la consulta de préstamos.
@RestController
@RequestMapping("/api/prestamos")
public class PrestamoRestController {

    private final PrestamoRepository prestamoRepository;

    // Inyección del repositorio de préstamos.
    public PrestamoRestController(PrestamoRepository prestamoRepository) {
        this.prestamoRepository = prestamoRepository;
    }

    // Endpoint para consultar todos los préstamos.
    @GetMapping
    public List<PrestamoResponseDTO> listarPrestamos() {
        return prestamoRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    // Endpoint para consultar un préstamo por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<PrestamoResponseDTO> obtenerPrestamo(
            @PathVariable Long id) {

        return prestamoRepository.findById(id)
                .map(this::convertirDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Conversión de la entidad Prestamo a su DTO de respuesta.
    private PrestamoResponseDTO convertirDTO(Prestamo prestamo) {
        return new PrestamoResponseDTO(
                prestamo.getId(),
                prestamo.getUsuario() != null
                        ? prestamo.getUsuario().getId() : null,
                prestamo.getLibro() != null
                        ? prestamo.getLibro().getId() : null,
                prestamo.getFechaPrestamo(),
                prestamo.getFechaDevolucion()
        );
    }
}
