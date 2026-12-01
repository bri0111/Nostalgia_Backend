
package com.tienda_backend.tienda_backend.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.tienda_backend.tienda_backend.entity.Pedido;
import com.tienda_backend.tienda_backend.entity.Producto;
import com.tienda_backend.tienda_backend.entity.Usuario;
import com.tienda_backend.tienda_backend.repository.PedidoRepository;
import com.tienda_backend.tienda_backend.repository.ProductoRepository;
import com.tienda_backend.tienda_backend.repository.UsuarioRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository) {

        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Crear una compra y guardarla en MongoDB
    public Pedido crearPedido(String emailAutenticado, Pedido datos) {

        Usuario usuario = buscarUsuario(emailAutenticado);

        if (datos == null ||
                datos.getProductos() == null ||
                datos.getProductos().isEmpty()) {
            throw new IllegalArgumentException(
                "El pedido debe contener productos");
        }

        Pedido.DatosEntrega entrega = datos.getDatosEntrega();

        if (entrega == null ||
                esVacio(entrega.nombre()) ||
                esVacio(entrega.apellido()) ||
                esVacio(entrega.correo()) ||
                esVacio(entrega.calle()) ||
                esVacio(entrega.region()) ||
                esVacio(entrega.comuna())) {
            throw new IllegalArgumentException(
                "Completa los datos de entrega obligatorios");
        }

        List<Pedido.ItemPedido> productosConfirmados =
                new ArrayList<>();

        double total = 0;

        for (Pedido.ItemPedido item : datos.getProductos()) {

            if (item == null ||
                    esVacio(item.id()) ||
                    item.cantidad() <= 0 ||
                    item.cantidad() > 99) {
                throw new IllegalArgumentException(
                    "Producto o cantidad no válida");
            }

            Producto producto = productoRepository
                    .findById(item.id())
                    .orElseThrow(() ->
                        new IllegalArgumentException(
                            "Producto no encontrado"));

            Double precio = producto.getPrecio();

            if (precio == null ||
                    !Double.isFinite(precio) ||
                    precio <= 0) {
                throw new IllegalArgumentException(
                    "El producto tiene un precio no válido");
            }

            int descuento = producto.getDescuento() == null
                    ? 0
                    : producto.getDescuento();

            if (descuento < 0 || descuento > 100) {
                throw new IllegalArgumentException(
                    "Descuento no válido");
            }

            double precioFinal = Math.round(
                precio * (1 - descuento / 100.0)
            );

            productosConfirmados.add(
                new Pedido.ItemPedido(
                    producto.getId(),
                    producto.getNombre(),
                    producto.getImagen(),
                    precioFinal,
                    item.cantidad()
                )
            );

            total += precioFinal * item.cantidad();
        }

        Pedido pedido = new Pedido();

        pedido.setUsuarioId(usuario.getId());
        pedido.setFecha(Instant.now());
        pedido.setProductos(productosConfirmados);
        pedido.setTotal(total);
        pedido.setEstado("Compra exitosa");
        pedido.setDatosEntrega(entrega);

        return pedidoRepository.save(pedido);
    }

    // Consultar las compras del usuario autenticado
    public List<Pedido> listarMisPedidos(
            String emailAutenticado) {

        Usuario usuario = buscarUsuario(emailAutenticado);

        return pedidoRepository.findByUsuarioId(
            usuario.getId()
        );
    }

    // Consultar todas las compras (para ADMIN)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Usuario no encontrado"));
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
