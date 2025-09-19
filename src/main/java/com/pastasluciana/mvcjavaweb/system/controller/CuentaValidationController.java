package com.pastasluciana.mvcjavaweb.system.controller;

import com.pastasluciana.mvcjavaweb.system.Repository.CuentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cuentas/validar")
public class CuentaValidationController {

    @Autowired
    private CuentaRepository cuentaRepository;

    @GetMapping("/email")
    public ResponseEntity<Boolean> validarEmail(@RequestParam String email, @RequestParam(required = false) Long id) {
        boolean exists = (id == null)
                ? cuentaRepository.findByEmail(email).isPresent()
                : cuentaRepository.existsByEmailAndIdNot(email, id);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/usuario")
    public ResponseEntity<Boolean> validarUsuario(@RequestParam String nombreUser, @RequestParam(required = false) Long id) {
        boolean exists = (id == null)
                ? cuentaRepository.findByNombreUser(nombreUser).isPresent()
                : cuentaRepository.existsByNombreUserAndIdNot(nombreUser, id);
        return ResponseEntity.ok(exists);
    }
}


