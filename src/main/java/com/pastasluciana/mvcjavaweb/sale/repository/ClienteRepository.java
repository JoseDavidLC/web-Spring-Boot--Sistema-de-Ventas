package com.pastasluciana.mvcjavaweb.sale.repository;

import com.pastasluciana.mvcjavaweb.sale.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findByDatosPersona_EstadoTrue();
}