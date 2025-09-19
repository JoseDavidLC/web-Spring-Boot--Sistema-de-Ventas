package com.pastasluciana.mvcjavaweb.system.controller;

import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import com.pastasluciana.mvcjavaweb.system.service.CuentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {
    @Autowired
    private CuentaService cuentaService;

    @ModelAttribute("cuenta")
    public Cuenta cuentaActual(Authentication auth) {
        if (auth != null) {
            return cuentaService.findByEmail(auth.getName()).orElse(null);
        }
        return null;
    }
}
