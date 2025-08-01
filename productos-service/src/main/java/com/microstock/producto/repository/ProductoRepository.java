package com.microstock.producto.repository;

import com.microstock.producto.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    // All CRUD operations are provided by JpaRepository
}