
package com.example.helloworld.controller;

import com.example.helloworld.dto.UsuarioResponseDTO;
import com.example.helloworld.model.Usuario;
import com.example.helloworld.repository.UsuarioRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Controlador REST para la consulta de usuarios.
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {

    private final UsuarioRepository usuarioRepository;

    // Inyección del repositorio de usuarios.
    public UsuarioRestController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Endpoint para consultar todos los usuarios.
    @GetMapping
    public List<UsuarioResponseDTO> listarUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    // Conversión de la entidad Usuario a su DTO de respuesta.
    private UsuarioResponseDTO convertirDTO(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getEmail(),
                usuario.getRol()
        );
    }
}
