package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Proveedor;
import com.pastasluciana.mvcjavaweb.inventory.repository.ProveedorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/info-proveedor")
public class InfoProveedorController {

    private final ProveedorRepository proveedorRepository;

    public InfoProveedorController(ProveedorRepository proveedorRepo) {
        this.proveedorRepository = proveedorRepo;
    }

    @GetMapping("/{id}")
    public Map<String, String> obtenerInfoProveedor(@PathVariable Long id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proveedor no encontrado"));

        return Map.of(
                "razonSocial", proveedor.getDatosPersona().getRazonSocial(),
                "email", proveedor.getDatosPersona().getEmail(),
                "direccion", proveedor.getDatosPersona().getDireccion()
        );
    }

}

