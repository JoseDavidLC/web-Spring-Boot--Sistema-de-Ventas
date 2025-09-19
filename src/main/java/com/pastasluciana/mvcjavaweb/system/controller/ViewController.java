package com.pastasluciana.mvcjavaweb.system.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Lote;
import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import com.pastasluciana.mvcjavaweb.inventory.service.LoteService;
import com.pastasluciana.mvcjavaweb.inventory.service.ProductoService;
import com.pastasluciana.mvcjavaweb.sale.enums.EstadoVenta;
import com.pastasluciana.mvcjavaweb.sale.model.Venta;
import com.pastasluciana.mvcjavaweb.sale.service.VentaService;
import com.pastasluciana.mvcjavaweb.system.Repository.CuentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;


@Controller
public class ViewController {
    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private VentaService ventaService;

    @Autowired
    private LoteService loteService;


    @GetMapping("/")
    public String indexPage(Model model){
        model.addAttribute("productos", productoService.obtenerProductosVentaActivos());
        return "index/index";
    }

    @GetMapping("/dashboard")
    public String homeDashboard(@RequestParam(value = "loginSuccess", required = false) Boolean loginSuccess,
                                Model model, Principal principal) {
        if (Boolean.TRUE.equals(loginSuccess)) {
            String email = principal.getName();
            cuentaRepository.findByEmail(email).ifPresent(cuenta ->
                    model.addAttribute("mensajeBienvenida", "Bienvenid@, " + cuenta.getNombreUser() + " 👋"));
        }



        // Obtener ventas del mes actual
        LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate lastDayOfMonth = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());

        List<Venta> ventas = ventaService.obtenerVentasPorFecha(firstDayOfMonth, lastDayOfMonth);

        long generadasCount = ventas.stream().filter(v -> v.getEstadoVenta() == EstadoVenta.GENERADA).count();
        long procesadasCount = ventas.stream().filter(v -> v.getEstadoVenta() == EstadoVenta.PROCESADA).count();
        long enviadasCount = ventas.stream().filter(v -> v.getEstadoVenta() == EstadoVenta.ENVIADA).count();
        long recibidasCount = ventas.stream().filter(v -> v.getEstadoVenta() == EstadoVenta.RECIBIDA).count();

        // Agregar los datos a la vista para la gráfica
        model.addAttribute("ventasGeneradas", generadasCount);
        model.addAttribute("ventasProcesadas", procesadasCount);
        model.addAttribute("ventasEnviadas", enviadasCount);
        model.addAttribute("ventasRecibidas", recibidasCount);

        // Obtener productos con lotes próximos a vencer
        List<Lote> lotesProximosAVencer = loteService.obtenerLotesProximosAVencer(LocalDate.now());
        List<Producto> productos = productoService.obtenerProductosVentaActivos();
        model.addAttribute("lotesProximosAVencer", lotesProximosAVencer);
        model.addAttribute("productos", productos);
        model.addAttribute("title", "home_Dashboard");
        model.addAttribute("content", "panel/panel");
        return "layouts/main_dashboard";
    }


    /*
    @GetMapping("/dashboard")
    public String homeDashboard(@RequestParam(value = "loginSuccess", required = false) Boolean loginSuccess,
                                Model model, Principal principal) {
        if (Boolean.TRUE.equals(loginSuccess)) {
            String email = principal.getName();
            cuentaRepository.findByEmail(email).ifPresent(cuenta ->
                    model.addAttribute("mensajeBienvenida", "Bienvenid@, " + cuenta.getNombreUser() + " 👋"));
        }

        model.addAttribute("title", "home_Dashboard");
        model.addAttribute("content", "panel/panel");
        return "layouts/main_dashboard";
    }
     */

        /*
    @GetMapping("/dashboard")
    public String homeDashboard (Model model){
        model.addAttribute("title","home_Dashboard");
        model.addAttribute("content","panel/panel");
        return "layouts/main_dashboard";  // Vista principal del panel de ADMIN

    }
     */

            /*
        if (Boolean.TRUE.equals(loginSuccess)) {
            model.addAttribute("mensajeBienvenida", "Bienvenido/a, " + principal.getName() + " 👋");
        }
         */

    @GetMapping("/error-403")
    public String error403() {
        return "alerts/error-403"; // Retorna la vista personalizada
    }


    @GetMapping("/prueba")
    public String pruebaView (Model model){
        model.addAttribute("title","Prueba");
        model.addAttribute("content","Suministro/create");
        return "layouts/main_dashboard";  // Vista principal del panel de ADMIN
    }


}
