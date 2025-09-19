package com.pastasluciana.mvcjavaweb.inventory.repository;

import com.pastasluciana.mvcjavaweb.inventory.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {

    // Filtra proveedores activos
    List<Proveedor> findByDatosPersona_EstadoTrue();
}