package com.pastasluciana.mvcjavaweb.commons.repository;

import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DatosPersonaRepository extends JpaRepository<DatosPersona, Long> {
    Optional<DatosPersona> findByEmail(String email);
    Optional<DatosPersona> findByNumeroCelular(String numeroCelular);
    Optional<DatosPersona> findByNumeroDocumento(String numeroDocumento);

    // Para actualización (excluyendo el ID actual)
    boolean existsByEmailAndIdNot(String email, Long id);
    boolean existsByNumeroCelularAndIdNot(String numeroCelular, Long id);
    boolean existsByNumeroDocumentoAndIdNot(String numeroDocumento, Long id);

}
