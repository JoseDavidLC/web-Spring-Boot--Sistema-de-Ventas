package com.pastasluciana.mvcjavaweb.commons.controller;


import com.pastasluciana.mvcjavaweb.commons.service.OpenStreetMapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UbicacionController {

    @Autowired
    private OpenStreetMapService osmService;

    @GetMapping("/departamentos")
    public List<String> obtenerDepartamentos() {
        return osmService.obtenerDepartamentos();
    }

    @GetMapping("/ciudades/{departamento}")
    public List<String> obtenerCiudades(@PathVariable String departamento) {
        return osmService.obtenerCiudades(departamento);
    }

}
