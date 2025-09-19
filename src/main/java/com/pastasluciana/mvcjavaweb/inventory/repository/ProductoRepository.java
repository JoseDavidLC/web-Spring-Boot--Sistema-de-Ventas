package com.pastasluciana.mvcjavaweb.inventory.repository;

import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    // Puedes agregar consultas personalizadas si es necesario
    Producto findByNombre(String nombre); // Ejemplo de consulta personalizada

    // filtra solo los productos con estado true(Activos)
    List<Producto> findByEstadoTrue();

    // Filtra productos activos y cuyo tipo de producto es "Venta" o "Insumo"
    List<Producto> findByEstadoTrueAndTipoProducto(String tipoProducto);

}
