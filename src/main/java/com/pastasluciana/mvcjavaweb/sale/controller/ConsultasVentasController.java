package com.pastasluciana.mvcjavaweb.sale.controller;

import com.pastasluciana.mvcjavaweb.sale.model.Venta;
import com.pastasluciana.mvcjavaweb.sale.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/consultas-venta")
public class ConsultasVentasController {

    @Autowired
    private VentaService ventaService;

    // Mostrar el formulario de consulta
    @GetMapping("/consultar")
    public String showConsultaForm(Model model) {
        // Crear un objeto vacío de venta para el formulario
        model.addAttribute("venta", new Venta());
        model.addAttribute("title","Consultar Compras");
        return "Cliente/consultar-compra"; // Thymeleaf template
    }

    // Procesar la consulta y mostrar detalles
    @PostMapping("/consultar-compra")
    public String consultarSuministro(@ModelAttribute("venta") Venta venta, Model model) {
        Optional<Venta> compraConsultada = ventaService.findByCodigo(venta.getCodigo());
        if (compraConsultada.isPresent()) {
            model.addAttribute("venta", compraConsultada.get());
            return "Cliente/detalles-compra"; // Mostrar detalles de la venta
        } else {
            model.addAttribute("mensajeError", "Compra no encontrado");
            return "Cliente/consultar-compra"; // Volver al formulario con mensaje
        }
    }


}
