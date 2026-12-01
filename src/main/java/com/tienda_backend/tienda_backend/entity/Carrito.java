
package com.tienda_backend.tienda_backend.entity;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "carritos")
public class Carrito {

    @Id
    private String usuarioId;

    private List<ItemCarrito> productos = new ArrayList<>();

    public Carrito() {
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(String usuarioId) {
        this.usuarioId = usuarioId;
    }

    public List<ItemCarrito> getProductos() {
        return productos;
    }

    public void setProductos(List<ItemCarrito> productos) {
        this.productos = productos;
    }

    public record ItemCarrito(
        String productoId,
        Integer cantidad
    ) {}
}
