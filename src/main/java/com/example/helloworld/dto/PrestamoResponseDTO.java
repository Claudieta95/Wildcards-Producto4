
package com.example.helloworld.dto;

import java.time.LocalDate;

// DTO para devolver la información de los préstamos.
public class PrestamoResponseDTO {

    private Long id;
    private Long usuarioId;
    private Long libroId;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;

    // Constructor con los datos del préstamo.
    public PrestamoResponseDTO(Long id, Long usuarioId, Long libroId,
                               LocalDate fechaPrestamo,
                               LocalDate fechaDevolucion) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.libroId = libroId;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
    }

    // Métodos getters para acceder a los datos.
    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public Long getLibroId() {
        return libroId;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }
}
