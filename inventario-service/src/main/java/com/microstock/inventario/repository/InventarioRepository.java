package com.microstock.inventario.repository;

import com.microstock.inventario.entity.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Long> {
    Optional<Inventario> findByProductoId(Long productoId);

    @Query("SELECT i FROM Inventario i WHERE i.productoId = :productoId")
    Optional<Inventario> buscarPorProductoId(@Param("productoId") Long productoId);


}