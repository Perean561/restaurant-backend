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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Registro de personal, inicio de sesión y gestión de equipo")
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

    private Optional<Usuario> findByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) return Optional.empty();
        return StreamSupport.stream(usuarioCrudRepository.findAll().spliterator(), false)
                .filter(u -> u.getId().equalsIgnoreCase(identifier)
                        || (u.getCorreoElectronico() != null
                        && u.getCorreoElectronico().equalsIgnoreCase(identifier)))
                .findFirst();
    }

    private boolean isCurrentUserAdmin(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return false;
        return findByIdentifier(auth.getName())
                .map(u -> "ADMIN".equalsIgnoreCase(u.getRol()))
                .orElse(false);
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
            description = "Valida credenciales y devuelve un token JWT Bearer junto con el rol e ID del empleado",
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

            Usuario usuario = findByIdentifier(request.getUsername()).orElse(null);
            String userId = usuario != null ? usuario.getId() : request.getUsername();
            String rol = usuario != null ? usuario.getRol() : "MESERO";
            String nombre = usuario != null
                    ? (usuario.getNombre() + " " + usuario.getApellido()).trim()
                    : userId;

            return ResponseEntity.ok(new AuthResponse(jwt, userId, rol, nombre));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @GetMapping("/users")
    @Operation(summary = "Listar empleados", description = "Devuelve los usuarios registrados")
    public ResponseEntity<List<UserSummary>> getUsers() {
        List<UserSummary> users = StreamSupport.stream(usuarioCrudRepository.findAll().spliterator(), false)
                .map(u -> new UserSummary(
                        u.getId(),
                        u.getNombre(),
                        u.getApellido(),
                        u.getTelefono(),
                        u.getRol(),
                        u.getCorreoElectronico()
                ))
                .toList();
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{id}")
    @Operation(summary = "Actualizar empleado (Solo ADMIN)")
    public ResponseEntity<UserSummary> updateUser(
            @PathVariable String id,
            @RequestBody UserUpdateRequest body,
            Authentication auth) {
        if (!isCurrentUserAdmin(auth)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso denegado: se requiere rol ADMIN");
        }

        Usuario existing = usuarioCrudRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado: " + id));

        if (body.correoElectronico() != null
                && !body.correoElectronico().equalsIgnoreCase(existing.getCorreoElectronico())
                && usuarioCrudRepository.existsByCorreoElectronico(body.correoElectronico())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo electrónico ya está en uso por otro usuario");
        }

        existing.setNombre(body.nombre());
        existing.setApellido(body.apellido());
        existing.setTelefono(body.telefono());
        existing.setRol(body.rol() != null ? body.rol() : existing.getRol());
        existing.setCorreoElectronico(body.correoElectronico());

        if (body.password() != null && !body.password().isBlank()) {
            existing.setPassword(passwordEncoder.encode(body.password()));
        }

        Usuario saved = usuarioCrudRepository.save(existing);
        return ResponseEntity.ok(new UserSummary(
                saved.getId(),
                saved.getNombre(),
                saved.getApellido(),
                saved.getTelefono(),
                saved.getRol(),
                saved.getCorreoElectronico()
        ));
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Eliminar empleado (Solo ADMIN)")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String id,
            Authentication auth) {
        if (!isCurrentUserAdmin(auth)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso denegado: se requiere rol ADMIN");
        }

        Usuario target = usuarioCrudRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado: " + id));

        if (auth.getName().equalsIgnoreCase(target.getId())
                || (target.getCorreoElectronico() != null
                && auth.getName().equalsIgnoreCase(target.getCorreoElectronico()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes eliminar tu propia cuenta activa");
        }

        try {
            usuarioCrudRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el usuario porque tiene comandas asociadas"
            );
        }
    }

    public record UserSummary(
            String id,
            String nombre,
            String apellido,
            String telefono,
            String rol,
            String correoElectronico
    ) {}

    public record UserUpdateRequest(
            String nombre,
            String apellido,
            String telefono,
            String rol,
            String correoElectronico,
            String password
    ) {}
}