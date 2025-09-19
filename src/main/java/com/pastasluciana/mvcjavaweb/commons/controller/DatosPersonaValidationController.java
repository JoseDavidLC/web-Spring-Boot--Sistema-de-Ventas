package com.pastasluciana.mvcjavaweb.commons.controller;

import com.pastasluciana.mvcjavaweb.commons.repository.DatosPersonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/datos-personales/validar")
public class DatosPersonaValidationController {

    @Autowired
    private DatosPersonaRepository datosPersonaRepository;

    @GetMapping("/email")
    public ResponseEntity<Boolean> validarEmail(@RequestParam String email, @RequestParam(required = false) Long id) {
        boolean exists = (id == null)
                ? datosPersonaRepository.findByEmail(email).isPresent()
                : datosPersonaRepository.existsByEmailAndIdNot(email, id);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/celular")
    public ResponseEntity<Boolean> validarCelular(@RequestParam String celular, @RequestParam(required = false) Long id) {
        boolean exists = (id == null)
                ? datosPersonaRepository.findByNumeroCelular(celular).isPresent()
                : datosPersonaRepository.existsByNumeroCelularAndIdNot(celular, id);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/documento")
    public ResponseEntity<Boolean> validarDocumento(@RequestParam String documento, @RequestParam(required = false) Long id) {
        boolean exists = (id == null)
                ? datosPersonaRepository.findByNumeroDocumento(documento).isPresent()
                : datosPersonaRepository.existsByNumeroDocumentoAndIdNot(documento, id);
        return ResponseEntity.ok(exists);
    }
}
