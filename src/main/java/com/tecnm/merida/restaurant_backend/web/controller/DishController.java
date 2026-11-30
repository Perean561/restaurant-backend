package com.tecnm.merida.restaurant_backend.web.controller;

import com.tecnm.merida.restaurant_backend.domain.Dish;
import com.tecnm.merida.restaurant_backend.domain.service.DishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dishes")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Dishes", description = "Catálogo de Platillos y Bebidas del Menú")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los platillos", description = "Devuelve el menú completo del restaurante")
    @ApiResponse(responseCode = "200", description = "Menú obtenido exitosamente")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    public ResponseEntity<List<Dish>> getAll() {
        return ResponseEntity.ok(dishService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener platillo por ID", description = "Devuelve un platillo específico si existe")
    @ApiResponse(responseCode = "200", description = "Platillo encontrado")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "404", description = "Platillo no encontrado")
    public ResponseEntity<Dish> getById(
            @Parameter(description = "ID del platillo", example = "1", required = true)
            @PathVariable("id") Integer dishId) {
        return dishService.getDish(dishId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(
            summary = "Crear nuevo platillo",
            description = "Agrega un nuevo platillo al menú",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Nuevo Platillo",
                                    value = """
                                            {
                                              "name": "Enchiladas Suizas",
                                              "category": "Plato Fuerte",
                                              "price": 135.00,
                                              "available": true
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "201", description = "Platillo creado exitosamente")
    @ApiResponse(responseCode = "400", description = "Datos del platillo inválidos")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "409", description = "Ya existe un platillo con ese nombre")
    public ResponseEntity<Dish> save(@RequestBody Dish dish) {
        return new ResponseEntity<>(dishService.save(dish), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar platillo",
            description = "Modifica el nombre, categoría, precio o disponibilidad de un platillo",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Actualizar Platillo",
                                    value = """
                                            {
                                              "name": "Enchiladas Suizas Especiales",
                                              "category": "Plato Fuerte",
                                              "price": 150.00,
                                              "available": true
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "200", description = "Platillo actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "404", description = "Platillo no encontrado")
    public ResponseEntity<Dish> update(
            @Parameter(description = "ID del platillo a actualizar", example = "1", required = true)
            @PathVariable("id") Integer id,
            @RequestBody Dish dish) {
        return ResponseEntity.ok(dishService.update(id, dish));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar platillo", description = "Elimina un platillo del menú si no está asociado a pedidos")
    @ApiResponse(responseCode = "200", description = "Platillo eliminado exitosamente")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "404", description = "Platillo no encontrado")
    @ApiResponse(responseCode = "409", description = "No se puede eliminar porque está asociado a un pedido")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID del platillo a eliminar", example = "1", required = true)
            @PathVariable("id") Integer dishId) {
        return dishService.delete(dishId)
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }
}