
package com.tienda_backend.tienda_backend.entity;

import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "pedidos")
public class Pedido {

    @Id
    private String id;

    private String usuarioId;
    private Instant fecha;
    private List<ItemPedido> productos;
    private Double total;
    private String estado;
    private DatosEntrega datosEntrega;

    public Pedido() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(String usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Instant getFecha() {
        return fecha;
    }

    public void setFecha(Instant fecha) {
        this.fecha = fecha;
    }

    public List<ItemPedido> getProductos() {
        return productos;
    }

    public void setProductos(List<ItemPedido> productos) {
        this.productos = productos;
    }

    
    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }


    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public DatosEntrega getDatosEntrega() {
        return datosEntrega;
    }

    public void setDatosEntrega(DatosEntrega datosEntrega) {
        this.datosEntrega = datosEntrega;
    }

    
    public record ItemPedido(
        String id,
        String nombre,
        String imagen,
        Double precio,
        int cantidad
    ) {}


    public record DatosEntrega(
        String nombre,
        String apellido,
        String correo,
        String calle,
        String departamento,
        String region,
        String comuna,
        String indicaciones
    ) {}
}
