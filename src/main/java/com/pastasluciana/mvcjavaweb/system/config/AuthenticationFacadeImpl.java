package com.pastasluciana.mvcjavaweb.system.config;


import com.pastasluciana.mvcjavaweb.system.Repository.AuthenticationFacade;
import com.pastasluciana.mvcjavaweb.system.Repository.CuentaRepository;
import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationFacadeImpl implements AuthenticationFacade {

    @Autowired
    private CuentaRepository cuentaRepository;

    @Override
    public Cuenta getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName(); // El username es el email
        return cuentaRepository.findByEmail(email).orElseThrow();
    }
}