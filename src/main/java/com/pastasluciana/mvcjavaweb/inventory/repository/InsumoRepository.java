package com.pastasluciana.mvcjavaweb.inventory.repository;

import com.pastasluciana.mvcjavaweb.inventory.model.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface InsumoRepository extends JpaRepository<Insumo, Long> {

    // Puedes agregar métodos personalizados aquí si lo necesitas
    boolean existsByCodigo(String codigo);

    // Llamar al procedimiento almacenado para actualizar el estado del insumo
    @Modifying
    @Query(value = "CALL actualizar_estado_insumo(:insumoId, :nuevoEstado)", nativeQuery = true)
    void actualizarEstadoInsumo(@Param("insumoId") Long insumoId, @Param("nuevoEstado") boolean nuevoEstado);

}

