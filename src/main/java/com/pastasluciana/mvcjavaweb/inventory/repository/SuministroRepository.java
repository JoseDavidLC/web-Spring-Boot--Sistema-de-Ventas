package com.pastasluciana.mvcjavaweb.inventory.repository;

import com.pastasluciana.mvcjavaweb.inventory.model.Suministro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SuministroRepository extends JpaRepository<Suministro, Long> {

    boolean existsByCodigo(String codigo);

    Optional<Suministro> findByCodigo(String codigo);

    // llama a los procedimientos

    @Modifying
    @Query(value = "CALL procesar_orden_suministro(:ordenId)", nativeQuery = true)
    void ejecutarProcedimientoProcesarOrdenSuministro(@Param("ordenId") Long ordenId);

    @Modifying
    @Query(value = "CALL actualizar_estado_orden_suministro(:ordenId, :nuevoEstado)", nativeQuery = true)
    void actualizarEstadoOrdenSuministro(@Param("ordenId") Long ordenId, @Param("nuevoEstado") int nuevoEstado);



}
