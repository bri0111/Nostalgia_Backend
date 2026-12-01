
package com.tienda_backend.tienda_backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.tienda_backend.tienda_backend.entity.Pedido;

public interface PedidoRepository
        extends MongoRepository<Pedido, String> {

    List<Pedido> findByUsuarioId(String usuarioId);

}
