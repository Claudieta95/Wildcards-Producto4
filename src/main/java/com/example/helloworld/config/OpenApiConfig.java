package com.example.helloworld.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()

                // Informacion general de la API
                .info(new Info()
                        .title("Wildcards - API REST Biblioteca")
                        .description("API RESTful para la gestion de libros, usuarios y prestamos de la biblioteca.")
                        .version("1.0.0")
                )

                // Configuracion de la autenticacion JWT
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                )

                // Categorias de la API
                .tags(List.of(
                        new Tag()
                                .name("Autenticacion")
                                .description("Obtencion de tokens JWT"),
                        new Tag()
                                .name("Libros")
                                .description("Consulta publica de libros"),
                        new Tag()
                                .name("Usuarios")
                                .description("Consulta protegida de usuarios"),
                        new Tag()
                                .name("Prestamos")
                                .description("Consulta protegida de prestamos")
                ));
    }

    // Personalizacion de los endpoints REST
    @Bean
    public OpenApiCustomizer apiDocumentation() {

        return openApi -> {

            // Endpoint de autenticacion
            Operation login = openApi.getPaths()
                    .get("/api/auth/login").getPost();

            login.setTags(List.of("Autenticacion"));
            login.setSummary("Iniciar sesion");
            login.setDescription(
                    "Autentica al usuario mediante su correo y contrasena y devuelve un token JWT valido durante una hora."
            );

            // Esquema de respuesta de autenticacion
            openApi.getComponents().addSchemas("LoginResponseDTO",
                    new ObjectSchema()
                            .addProperty("token",
                                    new StringSchema()
                                            .description("Token JWT de autenticacion"))
                            .addProperty("tokenType",
                                    new StringSchema()
                                            .example("Bearer"))
            );

            // Respuesta de autenticacion correcta
            login.getResponses().addApiResponse("200",
                    new ApiResponse()
                            .description("Autenticacion correcta")
                            .content(new Content()
                                    .addMediaType("application/json",
                                            new MediaType()
                                                    .schema(new Schema<>()
                                                            .$ref("#/components/schemas/LoginResponseDTO"))
                                    )
                            )
            );

            // Respuesta de autenticacion incorrecta
            login.getResponses().addApiResponse("401",
                    new ApiResponse()
                            .description("Credenciales incorrectas")
                            .content(new Content()
                                    .addMediaType("application/json",
                                            new MediaType()
                                                    .schema(new ObjectSchema()
                                                            .addProperty("error",
                                                                    new StringSchema()
                                                                            .example("Credenciales incorrectas")))
                                    )
                            )
            );

            // Endpoint publico: listar libros
            Operation libros = openApi.getPaths()
                    .get("/api/libros").getGet();

            libros.setTags(List.of("Libros"));
            libros.setSummary("Consultar todos los libros");
            libros.setDescription(
                    "Devuelve la lista de libros registrados en la biblioteca. No requiere autenticacion."
            );

            libros.getResponses().get("200")
                    .setDescription("Lista de libros obtenida correctamente");

            configurarRespuestaJson(libros);

            // Endpoint publico: consultar libro por ID
            Operation libro = openApi.getPaths()
                    .get("/api/libros/{id}").getGet();

            libro.setTags(List.of("Libros"));
            libro.setSummary("Consultar un libro por ID");
            libro.setDescription(
                    "Devuelve los datos de un libro mediante su identificador. No requiere autenticacion."
            );

            libro.getResponses().get("200")
                    .setDescription("Libro encontrado");

            libro.getResponses().addApiResponse("404",
                    new ApiResponse()
                            .description("Libro no encontrado"));

            documentarParametroId(libro, "Identificador del libro");

            configurarRespuestaJson(libro);

            // Endpoint protegido: listar usuarios
            Operation usuarios = openApi.getPaths()
                    .get("/api/usuarios").getGet();

            usuarios.setTags(List.of("Usuarios"));
            usuarios.setSummary("Consultar todos los usuarios");
            usuarios.setDescription(
                    "Devuelve la lista de usuarios registrados sin incluir sus contrasenas. Requiere un token JWT con rol ADMIN."
            );

            usuarios.getResponses().get("200")
                    .setDescription("Lista de usuarios obtenida correctamente");

            configurarRespuestaJson(usuarios);

            protegerEndpoint(usuarios);

            // Endpoint protegido: listar prestamos
            Operation prestamos = openApi.getPaths()
                    .get("/api/prestamos").getGet();

            prestamos.setTags(List.of("Prestamos"));
            prestamos.setSummary("Consultar todos los prestamos");
            prestamos.setDescription(
                    "Devuelve la lista de prestamos registrados. Requiere un token JWT con rol ADMIN."
            );

            prestamos.getResponses().get("200")
                    .setDescription("Lista de prestamos obtenida correctamente");

            configurarRespuestaJson(prestamos);

            protegerEndpoint(prestamos);

            // Endpoint protegido: consultar prestamo por ID
            Operation prestamo = openApi.getPaths()
                    .get("/api/prestamos/{id}").getGet();

            prestamo.setTags(List.of("Prestamos"));
            prestamo.setSummary("Consultar un prestamo por ID");
            prestamo.setDescription(
                    "Devuelve los datos de un prestamo mediante su identificador. Requiere un token JWT con rol ADMIN."
            );

            prestamo.getResponses().get("200")
                    .setDescription("Prestamo encontrado");

            prestamo.getResponses().addApiResponse("404",
                    new ApiResponse()
                            .description("Prestamo no encontrado"));

            documentarParametroId(prestamo, "Identificador del prestamo");

            configurarRespuestaJson(prestamo);

            protegerEndpoint(prestamo);
        };
    }

    // Documentacion de los parametros de identificacion
    private void documentarParametroId(
            Operation operation, String descripcion) {

        if (operation.getParameters() != null) {
            operation.getParameters().stream()
                    .filter(parameter -> "id".equals(parameter.getName()))
                    .forEach(parameter ->
                            parameter.setDescription(descripcion));
        }
    }

    // Configuracion del formato JSON de las respuestas
    private void configurarRespuestaJson(Operation operation) {

        ApiResponse response = operation.getResponses().get("200");

        if (response != null && response.getContent() != null) {

            Content content = response.getContent();

            if (content.containsKey("*/*")) {

                MediaType mediaType = content.get("*/*");

                content.remove("*/*");

                content.addMediaType("application/json", mediaType);
            }
        }
    }

    // Documentacion de la seguridad de los endpoints protegidos
    private void protegerEndpoint(Operation operation) {

        operation.addSecurityItem(
                new SecurityRequirement().addList("bearerAuth")
        );

        operation.getResponses().addApiResponse("401",
                new ApiResponse()
                        .description("Token JWT ausente, invalido o caducado"));

        operation.getResponses().addApiResponse("403",
                new ApiResponse()
                        .description("El usuario no tiene permisos de administrador"));
    }
}