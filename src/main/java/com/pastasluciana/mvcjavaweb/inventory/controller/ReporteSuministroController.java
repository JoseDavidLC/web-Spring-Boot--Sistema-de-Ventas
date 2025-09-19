package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import com.pastasluciana.mvcjavaweb.inventory.model.Suministro;
import com.pastasluciana.mvcjavaweb.inventory.model.SuministroProducto;
import com.pastasluciana.mvcjavaweb.inventory.service.ProductoService;
import com.pastasluciana.mvcjavaweb.inventory.service.SuministroService;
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
public class ReporteSuministroController {

    @Autowired
    private SuministroService suministroService;

    @Autowired
    private ProductoService productoService;


    @GetMapping("/reporte-suministros-productos")
    @PreAuthorize("hasAuthority('ver-reporte-inventario')")
    public String reporteSuministrosPorProducto(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes,
            @RequestParam(required = false) String tipoSuministro,
            Model model) {

        // Obtener todos los suministros con estado "true"
        List<Suministro> suministros = suministroService.obtenerTodos().stream()
                .filter(Suministro::getEstado)
                .collect(Collectors.toList());

        // Filtrar por mes si se especifica
        if (mes != null) {
            suministros = suministros.stream()
                    .filter(s -> YearMonth.from(s.getFechaHora()).equals(mes))
                    .collect(Collectors.toList());
        }

        // Filtrar por tipo de suministro (Insumo o Venta) si se especifica
        if (tipoSuministro != null && !tipoSuministro.isEmpty()) {
            suministros = suministros.stream()
                    .filter(s -> tipoSuministro.equalsIgnoreCase(s.getTipoSuministro()))
                    .collect(Collectors.toList());
        }

        // Mapear los suministros y agruparlos por producto
        Map<Producto, Integer> suministrosPorProducto = new HashMap<>();

        for (Suministro suministro : suministros) {
            for (SuministroProducto sp : suministro.getProductos()) {
                Producto producto = sp.getProducto();
                suministrosPorProducto.merge(producto, sp.getCantidad(), Integer::sum);
            }
        }

        // Ordenar los suministros por cantidad suministrada (de mayor a menor)
        LinkedHashMap<Producto, Integer> ordenado = suministrosPorProducto.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));

        // Preparar los datos para la gráfica
        List<String> labels = ordenado.keySet().stream()
                .map(p -> p.getNombre() + " (" + (
                        p.getPresentacion() != null && p.getPresentacion().getCaracteristica() != null
                                ? p.getPresentacion().getCaracteristica().getNombre()
                                : "Sin presentación"
                ) + ")")
                .collect(Collectors.toList());

        List<Integer> data = new ArrayList<>(ordenado.values());

        // Pasar los atributos al modelo para Thymeleaf
        model.addAttribute("mes", mes);
        model.addAttribute("tipoSuministro", tipoSuministro);
        model.addAttribute("suministrosPorProducto", ordenado); // Mapa de productos con su cantidad suministrada
        model.addAttribute("labelsChart", labels); // Etiquetas para la gráfica
        model.addAttribute("dataChart", data); // Datos para la gráfica
        model.addAttribute("title", "Reporte de Suministros por Producto");
        model.addAttribute("content", "reporte/suministros+productos");

        return "layouts/main_dashboard";
    }

}

