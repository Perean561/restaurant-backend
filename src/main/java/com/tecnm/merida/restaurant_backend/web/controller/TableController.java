package com.tecnm.merida.restaurant_backend.web.controller;

import com.tecnm.merida.restaurant_backend.domain.DiningTable;
import com.tecnm.merida.restaurant_backend.domain.service.TableService;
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
@RequestMapping("/tables")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Tables", description = "Catálogo de Mesas del Restaurante")
public class TableController {

    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las mesas", description = "Obtiene el catálogo completo de mesas registradas")
    @ApiResponse(responseCode = "200", description = "Lista de mesas obtenida correctamente")
    @ApiResponse(responseCode = "401", description = "No autorizado (Token JWT requerido)")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    public ResponseEntity<List<DiningTable>> getAll() {
        return ResponseEntity.ok(tableService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener mesa por ID", description = "Busca una mesa específica por su identificador")
    @ApiResponse(responseCode = "200", description = "Mesa encontrada")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "404", description = "Mesa no encontrada")
    public ResponseEntity<DiningTable> getById(
            @Parameter(description = "ID de la mesa", example = "1", required = true)
            @PathVariable("id") Integer tableId) {
        return tableService.getTable(tableId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(
            summary = "Registrar nueva mesa",
            description = "Crea una nueva mesa en el catálogo del restaurante",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Mesa VIP",
                                    value = """
                                            {
                                              "tableNumber": 10,
                                              "capacity": 6,
                                              "location": "Área VIP",
                                              "available": true
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "201", description = "Mesa creada exitosamente")
    @ApiResponse(responseCode = "400", description = "Datos de mesa inválidos")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "409", description = "El número de mesa ya existe")
    public ResponseEntity<DiningTable> save(@RequestBody DiningTable table) {
        return new ResponseEntity<>(tableService.save(table), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar mesa",
            description = "Actualiza los datos y disponibilidad de una mesa existente",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Actualizar Mesa",
                                    value = """
                                            {
                                              "tableNumber": 10,
                                              "capacity": 8,
                                              "location": "Terraza Techada",
                                              "available": true
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "200", description = "Mesa actualizada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "404", description = "Mesa no encontrada")
    public ResponseEntity<DiningTable> update(
            @Parameter(description = "ID de la mesa a actualizar", example = "1", required = true)
            @PathVariable("id") Integer id,
            @RequestBody DiningTable table) {
        return ResponseEntity.ok(tableService.update(id, table));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar mesa", description = "Elimina una mesa por su ID si no tiene pedidos asociados")
    @ApiResponse(responseCode = "200", description = "Mesa eliminada exitosamente")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "404", description = "Mesa no encontrada")
    @ApiResponse(responseCode = "409", description = "No se puede eliminar porque tiene pedidos asociados")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la mesa a eliminar", example = "1", required = true)
            @PathVariable("id") Integer tableId) {
        return tableService.delete(tableId)
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }
}