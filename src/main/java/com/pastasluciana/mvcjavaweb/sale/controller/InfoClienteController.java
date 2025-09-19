package com.pastasluciana.mvcjavaweb.sale.controller;


import com.pastasluciana.mvcjavaweb.sale.model.Cliente;
import com.pastasluciana.mvcjavaweb.sale.repository.ClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/info-cliente")
public class InfoClienteController {

    private final ClienteRepository clienteRepository;

    public InfoClienteController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @GetMapping("/{id}")
    public Map<String, String> obtenerInfoCliente(@PathVariable Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cliente no encontrado"));

        return Map.of(
                "razonSocial",cliente.getDatosPersona().getRazonSocial(),
                "email", cliente.getDatosPersona().getEmail(),
                "direccion", cliente.getDatosPersona().getDireccion()
        );
    }
}
