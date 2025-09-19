package com.pastasluciana.mvcjavaweb.inventory.repository;

import com.pastasluciana.mvcjavaweb.inventory.model.Caracteristica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CaracteristicaRepository extends JpaRepository<Caracteristica, Long> {
    // Métodos personalizados si es necesario
}
