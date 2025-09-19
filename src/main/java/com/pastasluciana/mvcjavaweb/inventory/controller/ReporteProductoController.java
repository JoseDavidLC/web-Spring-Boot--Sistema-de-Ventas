package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Lote;
import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import com.pastasluciana.mvcjavaweb.inventory.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class ReporteProductoController {

    @Autowired
    private ProductoService productoService;

    @GetMapping("/reporte-inventario")
    @PreAuthorize("hasAuthority('ver-reporte-inventario')")
    public String verReporteProducto(
            @RequestParam(required = false) Long productoId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth vencimiento,
            Model model) {

        // Cargar lista de productos para el selector
        model.addAttribute("productos", productoService.obtenerTodosProductos());

        if (productoId != null) {
            Optional<Producto> optProducto = productoService.obtenerProductoPorId(productoId);

            if (optProducto.isPresent()) {
                Producto producto = optProducto.get();

                // Filtrar lotes activos y por vencimiento si aplica
                List<Lote> lotes = producto.getLotes().stream()
                        .filter(Lote::getEstado)
                        .filter(l -> vencimiento == null || YearMonth.from(l.getFechaVencimiento()).equals(vencimiento))
                        .sorted(Comparator.comparing(Lote::getFechaVencimiento))
                        .collect(Collectors.toList());

                model.addAttribute("producto", producto);
                model.addAttribute("lotes", lotes);
            } else {
                model.addAttribute("error", "Producto no encontrado");
            }
        }

        model.addAttribute("vencimiento", vencimiento);
        model.addAttribute("content", "reporte/producto");

        return "layouts/main_dashboard";
    }
}
