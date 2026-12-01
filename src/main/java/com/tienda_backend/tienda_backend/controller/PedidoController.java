
package com.tienda_backend.tienda_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tienda_backend.tienda_backend.entity.Pedido;
import com.tienda_backend.tienda_backend.service.PedidoService;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // POST: guardar una compra en MongoDB
    @PostMapping
    public ResponseEntity<Pedido> crearPedido(
            @RequestBody Pedido pedido,
            Authentication authentication) {

        Pedido nuevo = pedidoService.crearPedido(
                authentication.getName(),
                pedido
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(nuevo);
    }

    // GET: consultar las compras del usuario
    @GetMapping("/mios")
    public ResponseEntity<List<Pedido>> misPedidos(
            Authentication authentication) {

        return ResponseEntity.ok(
                pedidoService.listarMisPedidos(
                        authentication.getName()
                )
        );
    }

    // Manejar errores de validación
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> manejarError(
            IllegalArgumentException ex) {

        return ResponseEntity
                .badRequest()
                .body(ex.getMessage());
    }
}
