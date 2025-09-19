package com.pastasluciana.mvcjavaweb.sale.repository;

import com.pastasluciana.mvcjavaweb.sale.enums.EstadoAtencion;
import com.pastasluciana.mvcjavaweb.sale.model.LeadRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadRequestRepository extends JpaRepository<LeadRequest, Long> {

    List<LeadRequest> findByEstadoAtencion(EstadoAtencion estado);
}
