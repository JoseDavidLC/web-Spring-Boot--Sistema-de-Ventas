package com.pastasluciana.mvcjavaweb.sale.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import com.pastasluciana.mvcjavaweb.sale.model.Venta;
import com.pastasluciana.mvcjavaweb.sale.model.VentaProducto;
import com.pastasluciana.mvcjavaweb.sale.service.VentaService;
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
public class ReporteVentasController {

    @Autowired
    private VentaService ventaService;

    @GetMapping("/reporte-ventas-productos")
    @PreAuthorize("hasAuthority('ver-reporte-venta')")
    public String reporteVentasPorProducto(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes,
            Model model) {

        List<Venta> ventas = ventaService.obtenerTodos().stream()
                .filter(Venta::getEstado)
                .collect(Collectors.toList());

        if (mes != null) {
            ventas = ventas.stream()
                    .filter(v -> YearMonth.from(v.getFechaHora()).equals(mes))
                    .collect(Collectors.toList());
        }

        Map<Producto, Integer> ventasPorProducto = new HashMap<>();

        for (Venta venta : ventas) {
            for (VentaProducto vp : venta.getProductos()) {
                Producto producto = vp.getProducto();
                if (!"Venta".equalsIgnoreCase(producto.getTipoProducto())) continue;
                ventasPorProducto.merge(producto, vp.getCantidad(), Integer::sum);
            }
        }

        // Ordenar
        LinkedHashMap<Producto, Integer> ordenado = ventasPorProducto.entrySet().stream()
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
        model.addAttribute("ventasPorProducto", ordenado); // clave = Producto, valor = cantidad
        model.addAttribute("labelsChart", labels);
        model.addAttribute("dataChart", data);
        model.addAttribute("title", "Reporte de Ventas por Producto");
        model.addAttribute("content", "reporte/productos+vendidos");

        return "layouts/main_dashboard";
    }


    @GetMapping("/reporte-ventas")
    @PreAuthorize("hasAuthority('ver-reporte-venta')")
    public String mostrarReporteVentas(
            @RequestParam(required = false) String mes,
            @RequestParam(required = false) String estadoVenta,
            @RequestParam(required = false) String estadoPago,
            Model model) {

        List<Venta> ventas = ventaService.obtenerTodos();

        // Filtro por mes si está presente
        if (mes != null && !mes.isEmpty()) {
            ventas = ventas.stream()
                    .filter(v -> v.getFechaHora().getMonth().name().equalsIgnoreCase(mes))
                    .collect(Collectors.toList());
        }

        // Filtro por estado de venta si está presente
        if (estadoVenta != null && !estadoVenta.isEmpty()) {
            ventas = ventas.stream()
                    .filter(v -> v.getEstadoVenta().name().equalsIgnoreCase(estadoVenta))
                    .collect(Collectors.toList());
        }

        // Filtro por estado de pago si está presente
        if (estadoPago != null && !estadoPago.isEmpty()) {
            ventas = ventas.stream()
                    .filter(v -> v.getEstadoPago().name().equalsIgnoreCase(estadoPago))
                    .collect(Collectors.toList());
        }

        // Estadísticas para gráfico por mes
        Map<String, Long> ventasPorMes = ventas.stream()
                .collect(Collectors.groupingBy(
                        v -> v.getFechaHora().getMonth().name(),
                        Collectors.counting()
                ));

        // Estadísticas para gráfico por estado de venta
        Map<String, Long> estadoVentaStats = ventas.stream()
                .collect(Collectors.groupingBy(
                        v -> v.getEstadoVenta().name(),
                        Collectors.counting()
                ));

        // Estadísticas para gráfico por estado de pago
        Map<String, Long> estadoPagoStats = ventas.stream()
                .collect(Collectors.groupingBy(
                        v -> v.getEstadoPago().name(),
                        Collectors.counting()
                ));

        model.addAttribute("mes", mes);
        model.addAttribute("estadoVenta", estadoVenta);
        model.addAttribute("estadoPago", estadoPago);
        model.addAttribute("ventas", ventas);
        model.addAttribute("ventasPorMes", ventasPorMes);
        model.addAttribute("estadoVentaStats", estadoVentaStats);
        model.addAttribute("estadoPagoStats", estadoPagoStats);
        model.addAttribute("title", "Reporte de Ventas");
        model.addAttribute("content", "reporte/ventas");

        return "layouts/main_dashboard";
    }


}

