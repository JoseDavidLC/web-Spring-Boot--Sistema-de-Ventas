package com.pastasluciana.mvcjavaweb.system.service;

import com.pastasluciana.mvcjavaweb.system.Repository.CuentaRepository;
import com.pastasluciana.mvcjavaweb.system.Repository.EmpleadoRepository;
import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

@Service
public class UserSessionService {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    public Empleado obtenerEmpleadoActual() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;
        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }

        Cuenta cuenta = cuentaRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada: " + email));

        return empleadoRepository.findByCuenta(cuenta)
                .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado para la cuenta: " + email));
    }


}
