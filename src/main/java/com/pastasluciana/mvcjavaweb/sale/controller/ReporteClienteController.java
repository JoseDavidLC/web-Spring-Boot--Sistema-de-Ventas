package com.pastasluciana.mvcjavaweb.sale.controller;

import com.pastasluciana.mvcjavaweb.sale.model.Cliente;
import com.pastasluciana.mvcjavaweb.sale.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ReporteClienteController {

    @Autowired
    private ClienteService clienteService;


    @GetMapping("/reporte-clientes")
    @PreAuthorize("hasAuthority('ver-reporte-venta')")
    public String mostrarReporteClientes(
            @RequestParam(required = false) String tipoDocumento,
            @RequestParam(required = false) String estado,
            Model model) {

        List<Cliente> clientes = clienteService.findAll();

        // Filtro por tipo de documento si está presente
        if (tipoDocumento != null && !tipoDocumento.isEmpty()) {
            clientes = clientes.stream()
                    .filter(c -> tipoDocumento.equalsIgnoreCase(c.getDatosPersona().getTipoDocumento()))
                    .collect(Collectors.toList());
        }

        // Filtro por estado si está presente
        if (estado != null && !estado.isEmpty()) {
            boolean estadoBoolean = estado.equalsIgnoreCase("activo");
            clientes = clientes.stream()
                    .filter(c -> c.getDatosPersona().getEstado() == estadoBoolean)
                    .collect(Collectors.toList());
        }

        // Recalcular estadísticas en base a los filtros aplicados
        Map<String, Long> tipoDocumentoStats = clientes.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getDatosPersona().getTipoDocumento(),
                        Collectors.counting()
                ));

        Map<String, Long> estadoStats = clientes.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getDatosPersona().getEstado() ? "Activo" : "Inactivo",
                        Collectors.counting()
                ));

        model.addAttribute("tipoDocumento", tipoDocumento);
        model.addAttribute("estado", estado);

        model.addAttribute("clientes", clientes);
        model.addAttribute("tipoDocumentoStats", tipoDocumentoStats);
        model.addAttribute("estadoStats", estadoStats);
        model.addAttribute("title", "Reporte de Clientes");
        model.addAttribute("content", "reporte/clientes");

        return "layouts/main_dashboard";

    }
//return "reporte/clientes";


    /*

    @GetMapping("/reporte-clientes")
    public String mostrarReporteClientes(Model model) {
        List<Cliente> clientes = clienteService.findAll();

        Map<String, Long> tipoDocumentoStats = clientes.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getDatosPersona().getTipoDocumento(),
                        Collectors.counting()
                ));

        Map<String, Long> estadoStats = clientes.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getDatosPersona().getEstado() ? "Activo" : "Inactivo",
                        Collectors.counting()
                ));

        model.addAttribute("clientes", clientes);
        model.addAttribute("tipoDocumentoStats", tipoDocumentoStats);
        model.addAttribute("estadoStats", estadoStats);
        model.addAttribute("title", "Reporte de Clientes");

        // Cargamos la vista parcial reporte/clientes.html dentro del layout
        model.addAttribute("content", "reporte/clientes");

        return "layouts/main_dashboard";
    }

     */



    /*
    @GetMapping("/reporte-clientes")
    public String mostrarReporteClientes(Model model) {
        List<Cliente> clientes = clienteService.findAll();

        Map<String, Long> tipoDocumentoStats = clientes.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getDatosPersona().getTipoDocumento(),
                        Collectors.counting()
                ));

        Map<String, Long> estadoStats = clientes.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getDatosPersona().getEstado() ? "Activo" : "Inactivo",
                        Collectors.counting()
                ));

        model.addAttribute("clientes", clientes);
        model.addAttribute("tipoDocumentoStats", tipoDocumentoStats);
        model.addAttribute("estadoStats", estadoStats);

        return "reporte/clientes"; // Esto debe coincidir con el nombre del HTML en templates
    }
     */
}
