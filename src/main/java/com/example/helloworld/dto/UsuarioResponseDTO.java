
package com.example.helloworld.dto;

// DTO para devolver la información de los usuarios sin datos sensibles.
public class UsuarioResponseDTO {

    private Long id;
    private String nombre;
    private String apellidos;
    private String email;
    private String rol;

    // Constructor con los datos del usuario.
    public UsuarioResponseDTO(Long id, String nombre, String apellidos,
                              String email, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.rol = rol;
    }

    // Métodos getters para acceder a los datos.
    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getEmail() {
        return email;
    }

    public String getRol() {
        return rol;
    }
}
