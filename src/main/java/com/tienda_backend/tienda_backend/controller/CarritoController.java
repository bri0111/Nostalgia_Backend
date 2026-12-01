
package com.tienda_backend.tienda_backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tienda_backend.tienda_backend.entity.Carrito;
import com.tienda_backend.tienda_backend.service.CarritoService;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    // GET: consultar el carrito desde MongoDB
    @GetMapping
    public ResponseEntity<Carrito> obtenerCarrito(
            Authentication authentication) {

        return ResponseEntity.ok(
            carritoService.obtenerCarrito(
                authentication.getName()
            )
        );
    }

    // PUT: guardar o actualizar el carrito
    @PutMapping
    public ResponseEntity<Carrito> actualizarCarrito(
            @RequestBody ActualizarCarritoRequest datos,
            Authentication authentication) {

        Carrito carrito = carritoService.guardarCarrito(
            authentication.getName(),
            datos.productos()
        );

        return ResponseEntity.ok(carrito);
    }

    // DELETE: vaciar el carrito
    @DeleteMapping
    public ResponseEntity<Carrito> vaciarCarrito(
            Authentication authentication) {

        return ResponseEntity.ok(
            carritoService.vaciarCarrito(
                authentication.getName()
            )
        );
    }

    // Datos que recibimos desde React
    public record ActualizarCarritoRequest(
        List<Carrito.ItemCarrito> productos
    ) {}

    // Errores de validación
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> manejarError(
            IllegalArgumentException ex) {

        return ResponseEntity
            .badRequest()
            .body(ex.getMessage());
    }
}
