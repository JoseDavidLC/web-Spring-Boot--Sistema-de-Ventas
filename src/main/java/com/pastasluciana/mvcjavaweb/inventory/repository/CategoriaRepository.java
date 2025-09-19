package com.pastasluciana.mvcjavaweb.inventory.repository;

import com.pastasluciana.mvcjavaweb.inventory.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    // Filtra las categorias activas
    List<Categoria> findByCaracteristica_EstadoTrue();

    // CategoriaRepository
    @Query("SELECT DISTINCT c FROM Categoria c JOIN c.productos p WHERE p.tipoProducto = 'Venta' AND p.estado = true")
    List<Categoria> findDistinctByProductos_TipoProductoAndProductos_Estado(String tipoProducto, boolean estado);

    @Query("SELECT DISTINCT c FROM Categoria c JOIN c.productos p WHERE p.tipoProducto = :tipoProducto AND p.estado = :estado")
    List<Categoria> findDistinctByTipoProductoAndEstado(@Param("tipoProducto") String tipoProducto, @Param("estado") boolean estado);


}
