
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

import com.tienda_backend.tienda_backend.entity.Favoritos;
import com.tienda_backend.tienda_backend.service.FavoritosService;

@RestController
@RequestMapping("/api/favoritos")
public class FavoritosController {

    private final FavoritosService favoritosService;

    public FavoritosController(FavoritosService favoritosService) {
        this.favoritosService = favoritosService;
    }

    // GET: consultar favoritos del usuario autenticado
    @GetMapping
    public ResponseEntity<Favoritos> obtenerFavoritos(
            Authentication authentication) {

        return ResponseEntity.ok(
            favoritosService.obtenerFavoritos(
                authentication.getName()
            )
        );
    }

    // PUT: guardar o actualizar favoritos
    @PutMapping
    public ResponseEntity<Favoritos> actualizarFavoritos(
            @RequestBody ActualizarFavoritosRequest datos,
            Authentication authentication) {

        Favoritos favoritos = favoritosService.guardarFavoritos(
            authentication.getName(),
            datos.productoIds()
        );

        return ResponseEntity.ok(favoritos);
    }

    // DELETE: vaciar la lista de favoritos
    @DeleteMapping
    public ResponseEntity<Favoritos> vaciarFavoritos(
            Authentication authentication) {

        return ResponseEntity.ok(
            favoritosService.vaciarFavoritos(
                authentication.getName()
            )
        );
    }

    // Datos recibidos desde React
    public record ActualizarFavoritosRequest(
        List<String> productoIds
    ) {}

    // Manejo de errores de validación
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> manejarError(
            IllegalArgumentException ex) {

        return ResponseEntity
                .badRequest()
                .body(ex.getMessage());
    }
}
