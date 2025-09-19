package com.pastasluciana.mvcjavaweb.sale.repository;

import com.pastasluciana.mvcjavaweb.sale.model.VentaProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VentaProductoRepository extends JpaRepository<VentaProducto,Long> {
}
