package com.pastasluciana.mvcjavaweb.inventory.repository;

import com.pastasluciana.mvcjavaweb.inventory.model.Presentacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PresentacionRepository extends JpaRepository<Presentacion, Long> {
    // Filtra las categorias activas
    List<Presentacion> findByCaracteristica_EstadoTrue();


    @Query("SELECT DISTINCT p FROM Presentacion p JOIN p.productos prod WHERE prod.tipoProducto = 'Venta' AND prod.estado = true")
    List<Presentacion> findDistinctByProductos_TipoProductoAndProductos_Estado(String tipoProducto, boolean estado);

    @Query("SELECT DISTINCT p FROM Presentacion p JOIN p.productos prod WHERE prod.tipoProducto = :tipoProducto AND prod.estado = :estado")
    List<Presentacion> findDistinctByTipoProductoAndEstado(@Param("tipoProducto") String tipoProducto, @Param("estado") boolean estado);


}
