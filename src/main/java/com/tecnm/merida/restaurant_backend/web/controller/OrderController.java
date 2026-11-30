package com.tecnm.merida.restaurant_backend.web.controller;

import com.tecnm.merida.restaurant_backend.domain.Order;
import com.tecnm.merida.restaurant_backend.domain.service.OrderService;
import com.tecnm.merida.restaurant_backend.web.dto.OrderRequest;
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
@RequestMapping("/orders")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Orders", description = "Gestión de Pedidos y Detalles (Persistencia Maestro-Detalle en Cascada)")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los pedidos", description = "Obtiene todos los pedidos junto con sus detalles anidados")
    @ApiResponse(responseCode = "200", description = "Lista de pedidos obtenida")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    public ResponseEntity<List<Order>> getAll() {
        return ResponseEntity.ok(orderService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pedido por ID", description = "Consulta un pedido maestro y todos sus platillos detallados")
    @ApiResponse(responseCode = "200", description = "Pedido encontrado")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    public ResponseEntity<Order> getById(
            @Parameter(description = "ID del pedido", example = "1", required = true)
            @PathVariable("id") Integer orderId) {
        return orderService.getOrder(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(
            summary = "Crear pedido (Maestro-Detalle)",
            description = "Registra un pedido maestro y persiste automáticamente todos sus detalles en cascada calculando subtotales y total",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Pedido Completo con Detalles",
                                    value = """
                                            {
                                              "tableId": 1,
                                              "userId": "USR01",
                                              "paymentMethod": "TARJETA",
                                              "comments": "Sin cebolla en los tacos",
                                              "items": [
                                                {
                                                  "dishId": 1,
                                                  "quantity": 2,
                                                  "notes": "Con salsa verde aparte"
                                                },
                                                {
                                                  "dishId": 2,
                                                  "quantity": 1,
                                                  "notes": "Con poco hielo"
                                                }
                                              ]
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "201", description = "Pedido y detalles creados en cascada exitosamente")
    @ApiResponse(responseCode = "400", description = "Datos del pedido inválidos o lista de platillos vacía")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "404", description = "Mesa, usuario o platillo no encontrado")
    public ResponseEntity<Order> create(@RequestBody OrderRequest request) {
        return new ResponseEntity<>(orderService.save(request.toOrder()), HttpStatus.CREATED);
    }

    @PutMapping("/{id}/status")
    @Operation(
            summary = "Actualizar estado de pedido",
            description = "Cambia el estado del pedido (ej. PAGADO) y libera automáticamente la mesa asociada",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Cerrar y Pagar Pedido",
                                    value = """
                                            {
                                              "state": "PAGADO",
                                              "paymentMethod": "EFECTIVO"
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "200", description = "Estado del pedido actualizado")
    @ApiResponse(responseCode = "400", description = "Estado inválido")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    public ResponseEntity<Order> updateStatus(
            @Parameter(description = "ID del pedido", example = "1", required = true)
            @PathVariable("id") Integer id,
            @RequestBody OrderStatusRequest body) {
        return ResponseEntity.ok(orderService.updateStatus(id, body.state(), body.paymentMethod()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar pedido", description = "Elimina el pedido maestro y sus detalles en cascada")
    @ApiResponse(responseCode = "200", description = "Pedido eliminado")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID del pedido a eliminar", example = "1", required = true)
            @PathVariable("id") Integer orderId) {
        return orderService.delete(orderId)
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }

    public record OrderStatusRequest(String state, String paymentMethod) {}
}