package com.pastasluciana.mvcjavaweb.inventory.repository;

import com.pastasluciana.mvcjavaweb.inventory.model.Lote;
import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoteRepository extends JpaRepository<Lote, Long> {
    // Aquí puedes agregar métodos personalizados si es necesario

    // Obtener todos los lotes activos
    List<Lote> findByEstadoTrue();


    //Lotes asociados a un producto
    public List<Lote> findByProducto(Producto producto);

    //Lotes asociados a un producto pero el lote este activo
    public List<Lote> findByProductoAndEstadoTrue(Producto producto);

    // Buscar lotes activos cuya fecha de vencimiento ya haya pasado
    List<Lote> findByEstadoTrueAndFechaVencimientoBefore(LocalDate fecha);

    @Query("SELECT COUNT(sp) > 0 FROM SuministroProducto sp WHERE sp.lote.id = :loteId")
    boolean existsInSuministroProducto(@Param("loteId") Long loteId);

    @Query("SELECT COUNT(vp) > 0 FROM VentaProducto vp WHERE vp.lote.id = :loteId")
    boolean existsInVentaProducto(@Param("loteId") Long loteId);

    @Query("SELECT COUNT(inp) > 0 FROM InsumoProducto inp WHERE inp.lote.id = :loteId")
    boolean existsInsumoProducto(@Param("loteId") Long loteId);

    @Modifying
    @Query(value = "CALL actualizar_stock_estado_lote(:loteId, :nuevoEstado)", nativeQuery = true)
    void actualizarStockYEstadoLote(@Param("loteId") Long loteId, @Param("nuevoEstado") boolean nuevoEstado);

    @Query("SELECT l FROM Lote l WHERE l.fechaVencimiento BETWEEN :fechaActual AND :ultimoDiaDelMes")
    List<Lote> findLotesProximosAVencer(@Param("fechaActual") LocalDate fechaActual, @Param("ultimoDiaDelMes") LocalDate ultimoDiaDelMes);


}