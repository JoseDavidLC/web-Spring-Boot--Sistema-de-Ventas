package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Insumo;
import com.pastasluciana.mvcjavaweb.inventory.model.InsumoProducto;
import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import com.pastasluciana.mvcjavaweb.inventory.service.InsumoService;
import com.pastasluciana.mvcjavaweb.inventory.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class ReporteInsumosController {

    @Autowired
    private InsumoService insumoService;

    @Autowired
    private ProductoService productoService;

    @GetMapping("/reporte-insumos-productos")
    @PreAuthorize("hasAuthority('ver-reporte-inventario')")
    public String reporteInsumosPorProducto(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes,
            Model model) {

        List<Insumo> insumos = insumoService.obtenerTodos().stream()
                .filter(Insumo::getEstado) // Filtramos solo los insumos activos
                .collect(Collectors.toList());

        if (mes != null) {
            // Filtramos por mes
            insumos = insumos.stream()
                    .filter(i -> YearMonth.from(i.getFechaHora()).equals(mes))
                    .collect(Collectors.toList());
        }

        Map<Producto, Integer> insumosPorProducto = new HashMap<>();

        // Recorremos los insumos para agruparlos por producto
        for (Insumo insumo : insumos) {
            for (InsumoProducto ip : insumo.getProductos()) {
                Producto producto = ip.getProducto();
                insumosPorProducto.merge(producto, ip.getCantidad(), Integer::sum);
            }
        }

        // Ordenar por cantidad de insumo más usado
        LinkedHashMap<Producto, Integer> ordenado = insumosPorProducto.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));

        // Para Chart.js
        List<String> labels = ordenado.keySet().stream()
                .map(p -> p.getNombre() + " (" + (
                        p.getPresentacion() != null && p.getPresentacion().getCaracteristica() != null
                                ? p.getPresentacion().getCaracteristica().getNombre()
                                : "Sin presentación"
                ) + ")")
                .toList();

        List<Integer> data = new ArrayList<>(ordenado.values());

        model.addAttribute("mes", mes);
        model.addAttribute("insumosPorProducto", ordenado); // clave = Producto, valor = cantidad
        model.addAttribute("labelsChart", labels);
        model.addAttribute("dataChart", data);
        model.addAttribute("title", "Reporte de Insumos más Usados");
        model.addAttribute("content", "reporte/insumos+usados");

        return "layouts/main_dashboard";
    }
}

