package com.pastasluciana.mvcjavaweb.inventory.repository;

import com.pastasluciana.mvcjavaweb.inventory.model.Marca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarcaRepository extends JpaRepository<Marca, Long> {
    // Filtra las marcas activas
    List<Marca> findByCaracteristica_EstadoTrue();

    @Query("SELECT DISTINCT m FROM Marca m JOIN m.productos p WHERE p.tipoProducto = :tipoProducto AND p.estado = :estado")
    List<Marca> findDistinctByTipoProductoAndEstado(@Param("tipoProducto") String tipoProducto, @Param("estado") boolean estado);

}
