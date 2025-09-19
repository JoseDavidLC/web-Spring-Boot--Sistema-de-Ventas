package com.pastasluciana.mvcjavaweb.sale.repository;

import com.pastasluciana.mvcjavaweb.sale.enums.EstadoPago;
import com.pastasluciana.mvcjavaweb.sale.enums.EstadoVenta;
import com.pastasluciana.mvcjavaweb.sale.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {

    boolean existsByCodigo(String codigo);

    Optional<Venta> findByCodigo(String codigo);

    List<Venta> findByEstadoVenta(EstadoVenta estadoVenta);

    List<Venta> findByEstadoPago(EstadoPago estadoPago);

    // Buscar ventas activas con estado ENVIADA
    List<Venta> findByEstadoTrueAndEstadoVentaAndFechaHoraBefore(EstadoVenta estadoVenta, LocalDateTime fecha);

    @Modifying
    @Query(value = "CALL actualizar_stock_estado_venta(:ventaId, :nuevoEstado)", nativeQuery = true)
    void actualizarEstadoVenta(@Param("ventaId") Long ventaId, @Param("nuevoEstado") int nuevoEstado);

    List<Venta> findByFechaHoraBetween(LocalDateTime startDate, LocalDateTime endDate);

}
