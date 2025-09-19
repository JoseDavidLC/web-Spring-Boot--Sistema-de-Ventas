package com.pastasluciana.mvcjavaweb.inventory.repository;

import com.pastasluciana.mvcjavaweb.inventory.model.InsumoProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InsumoProductoRepository extends JpaRepository<InsumoProducto, Long> {

    // Puedes agregar métodos personalizados aquí si lo necesitas
}

