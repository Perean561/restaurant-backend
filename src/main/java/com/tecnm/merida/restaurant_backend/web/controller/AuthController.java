package com.tecnm.merida.restaurant_backend.web.controller;

import com.tecnm.merida.restaurant_backend.domain.dto.AuthRequest;
import com.tecnm.merida.restaurant_backend.domain.dto.AuthResponse;
import com.tecnm.merida.restaurant_backend.domain.dto.RegisterRequest;
import com.tecnm.merida.restaurant_backend.persistence.crud.UsuarioCrudRepository;
import com.tecnm.merida.restaurant_backend.persistence.entity.Usuario;
import com.tecnm.merida.restaurant_backend.web.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Registro de personal y generación de token JWT")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioCrudRepository usuarioCrudRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          UsuarioCrudRepository usuarioCrudRepository,
                          PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.usuarioCrudRepository = usuarioCrudRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    @Operation(
            summary = "Registrar usuario",
            description = "Registra un nuevo empleado/usuario con contraseña encriptada mediante BCrypt",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Nuevo Mesero",
                                    value = """
                                            {
                                              "id": "USR02",
                                              "nombre": "Carlos",
                                              "apellido": "Gomez",
                                              "telefono": "9998887766",
                                              "rol": "MESERO",
                                              "correoElectronico": "carlos@restaurante.com",
                                              "password": "password123"
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "201", description = "Usuario registrado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "El ID o correo ya existe")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        if (request.getId() == null || request.getId().isBlank()
                || request.getCorreoElectronico() == null || request.getCorreoElectronico().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("ID, correo y password son obligatorios");
        }
        if (usuarioCrudRepository.existsById(request.getId()) || usuarioCrudRepository.existsByCorreoElectronico(request.getCorreoElectronico())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("El ID o correo electrónico ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setId(request.getId());
        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setTelefono(request.getTelefono());
        usuario.setRol(request.getRol() != null ? request.getRol() : "MESERO");
        usuario.setCorreoElectronico(request.getCorreoElectronico());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));

        usuarioCrudRepository.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body("Usuario registrado correctamente");
    }

    @PostMapping("/login")
    @Operation(
            summary = "Iniciar sesión",
            description = "Valida credenciales y devuelve un token JWT Bearer para autorizar peticiones",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Credenciales Admin",
                                    value = """
                                            {
                                              "username": "admin@restaurante.com",
                                              "password": "123456"
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "200", description = "Autenticación exitosa")
    @ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
            String jwt = jwtUtil.generateToken(request.getUsername());
            return ResponseEntity.ok(new AuthResponse(jwt));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}