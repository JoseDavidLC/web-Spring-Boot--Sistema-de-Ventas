package com.pastasluciana.mvcjavaweb.sale.repository;

import com.pastasluciana.mvcjavaweb.sale.model.RegistroPago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegistroPagoRepository extends JpaRepository<RegistroPago, Long> {

}
