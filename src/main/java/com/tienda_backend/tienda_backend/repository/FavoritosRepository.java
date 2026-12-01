
package com.tienda_backend.tienda_backend.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.tienda_backend.tienda_backend.entity.Favoritos;

public interface FavoritosRepository
        extends MongoRepository<Favoritos, String> {
}
