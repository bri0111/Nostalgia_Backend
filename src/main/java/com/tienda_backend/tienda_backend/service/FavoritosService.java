
package com.tienda_backend.tienda_backend.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.tienda_backend.tienda_backend.entity.Favoritos;
import com.tienda_backend.tienda_backend.entity.Usuario;
import com.tienda_backend.tienda_backend.repository.FavoritosRepository;
import com.tienda_backend.tienda_backend.repository.ProductoRepository;
import com.tienda_backend.tienda_backend.repository.UsuarioRepository;

@Service
public class FavoritosService {

    private final FavoritosRepository favoritosRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public FavoritosService(
            FavoritosRepository favoritosRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository) {

        this.favoritosRepository = favoritosRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Consultar los favoritos del usuario autenticado
    public Favoritos obtenerFavoritos(String email) {

        Usuario usuario = buscarUsuario(email);

        return favoritosRepository.findById(usuario.getId())
                .orElseGet(() -> {
                    Favoritos favoritos = new Favoritos();
                    favoritos.setUsuarioId(usuario.getId());
                    return favoritos;
                });
    }

    // Guardar o actualizar favoritos en MongoDB
    public Favoritos guardarFavoritos(
            String email,
            List<String> productoIds) {

        Usuario usuario = buscarUsuario(email);

        if (productoIds == null) {
            throw new IllegalArgumentException(
                "La lista de favoritos es obligatoria"
            );
        }

        Set<String> idsValidados = new LinkedHashSet<>();

        for (String productoId : productoIds) {

            if (productoId == null || productoId.isBlank()) {
                throw new IllegalArgumentException(
                    "El ID del producto no es válido"
                );
            }

            if (!productoRepository.existsById(productoId)) {
                throw new IllegalArgumentException(
                    "El producto no existe en MongoDB"
                );
            }

            idsValidados.add(productoId);
        }

        Favoritos favoritos = new Favoritos();
        favoritos.setUsuarioId(usuario.getId());
        favoritos.setProductoIds(
            new ArrayList<>(idsValidados)
        );

        return favoritosRepository.save(favoritos);
    }

    // Vaciar todos los favoritos
    public Favoritos vaciarFavoritos(String email) {
        return guardarFavoritos(
            email,
            new ArrayList<>()
        );
    }

    // Identificar al usuario por su correo
    private Usuario buscarUsuario(String email) {

        return usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Usuario no encontrado"
                    )
                );
    }
}
