package com.pastasluciana.mvcjavaweb.system.Repository;

import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
    // Método para encontrar empleado por cuenta
    Optional<Empleado> findByCuenta(Cuenta cuenta);

    Optional<Empleado> findByCuentaId(Long cuentaId);
}
