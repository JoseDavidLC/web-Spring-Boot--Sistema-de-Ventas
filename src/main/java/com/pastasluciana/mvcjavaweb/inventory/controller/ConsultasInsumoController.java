package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Suministro;
import com.pastasluciana.mvcjavaweb.inventory.service.SuministroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/consultas-insumo")
public class ConsultasInsumoController {

    @Autowired
    private SuministroService suministroService;

    // Mostrar el formulario de consulta
    @GetMapping("/consultar")
    public String showConsultaForm(Model model) {
        // Crear un objeto vacío de suministro para el formulario
        model.addAttribute("suministro", new Suministro());
        return "Proveedor/consultar-suministro"; // Thymeleaf template
    }

    // Procesar la consulta y mostrar detalles
    @PostMapping("/consultar-suministro")
    public String consultarSuministro(@ModelAttribute("suministro") Suministro suministro, Model model) {
        Optional<Suministro> suministroConsultado = suministroService.findByCodigo(suministro.getCodigo());
        if (suministroConsultado.isPresent()) {
            model.addAttribute("suministro", suministroConsultado.get());
            return "Proveedor/detalles-suministro"; // Mostrar detalles del suministro
        } else {
            model.addAttribute("mensajeError", "Suministro no encontrado");
            return "Proveedor/consultar-suministro"; // Volver al formulario con mensaje
        }
    }
}
