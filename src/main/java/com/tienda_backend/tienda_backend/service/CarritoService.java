
package com.tienda_backend.tienda_backend.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.tienda_backend.tienda_backend.entity.Carrito;
import com.tienda_backend.tienda_backend.entity.Usuario;
import com.tienda_backend.tienda_backend.repository.CarritoRepository;
import com.tienda_backend.tienda_backend.repository.ProductoRepository;
import com.tienda_backend.tienda_backend.repository.UsuarioRepository;

@Service
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public CarritoService(
            CarritoRepository carritoRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository) {

        this.carritoRepository = carritoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Consultar el carrito del usuario autenticado
    public Carrito obtenerCarrito(String email) {

        Usuario usuario = buscarUsuario(email);

        return carritoRepository.findById(usuario.getId())
                .orElseGet(() -> {
                    Carrito carrito = new Carrito();
                    carrito.setUsuarioId(usuario.getId());
                    return carrito;
                });
    }

    // Guardar o actualizar el carrito en MongoDB
    public Carrito guardarCarrito(
            String email,
            List<Carrito.ItemCarrito> productos) {

        Usuario usuario = buscarUsuario(email);

        if (productos == null) {
            throw new IllegalArgumentException(
                    "La lista de productos es obligatoria");
        }

        Map<String, Integer> cantidades = new LinkedHashMap<>();

        for (Carrito.ItemCarrito item : productos) {

            if (item == null ||
                    item.productoId() == null ||
                    item.productoId().isBlank() ||
                    item.cantidad() == null ||
                    item.cantidad() <= 0) {

                throw new IllegalArgumentException(
                        "Producto o cantidad no válida");
            }

            if (!productoRepository.existsById(item.productoId())) {
                throw new IllegalArgumentException(
                        "El producto no existe en MongoDB");
            }

            cantidades.merge(
                    item.productoId(),
                    item.cantidad(),
                    Integer::sum
            );

            if (cantidades.get(item.productoId()) > 99) {
                throw new IllegalArgumentException(
                        "La cantidad máxima es 99 por producto");
            }
        }

        List<Carrito.ItemCarrito> itemsValidados =
                new ArrayList<>();

        for (Map.Entry<String, Integer> entrada :
                cantidades.entrySet()) {

            itemsValidados.add(
                    new Carrito.ItemCarrito(
                            entrada.getKey(),
                            entrada.getValue()
                    )
            );
        }

        Carrito carrito = new Carrito();
        carrito.setUsuarioId(usuario.getId());
        carrito.setProductos(itemsValidados);

        return carritoRepository.save(carrito);
    }

    // Vaciar el carrito en MongoDB
    public Carrito vaciarCarrito(String email) {
        return guardarCarrito(email, new ArrayList<>());
    }

    // Identificar al usuario mediante su email
    private Usuario buscarUsuario(String email) {

        return usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado"));
    }
}
