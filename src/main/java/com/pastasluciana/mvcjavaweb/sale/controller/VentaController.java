package com.pastasluciana.mvcjavaweb.sale.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Suministro;
import com.pastasluciana.mvcjavaweb.inventory.service.*;
import com.pastasluciana.mvcjavaweb.sale.dto.VentaDTO;
import com.pastasluciana.mvcjavaweb.sale.enums.EstadoVenta;
import com.pastasluciana.mvcjavaweb.sale.model.Venta;
import com.pastasluciana.mvcjavaweb.sale.repository.VentaRepository;
import com.pastasluciana.mvcjavaweb.sale.service.ClienteService;
import com.pastasluciana.mvcjavaweb.sale.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/ventas")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private  LoteService loteService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private MarcaService marcaService;

    @Autowired
    private PresentacionService presentacionService;

    @GetMapping
    @PreAuthorize("hasAuthority('ver-venta')")
    public String listarVentas(Model model){

        List<Venta> ventas = ventaService.obtenerTodos();

        long generadasCount = ventas.stream().filter(v -> v.getEstadoVenta() == EstadoVenta.GENERADA).count();
        long procesadasCount = ventas.stream().filter(v -> v.getEstadoVenta() == EstadoVenta.PROCESADA).count();
        long enviadasCount = ventas.stream().filter(v -> v.getEstadoVenta() == EstadoVenta.ENVIADA).count();
        long recibidasCount = ventas.stream().filter(v -> v.getEstadoVenta() == EstadoVenta.RECIBIDA).count();

        model.addAttribute("ventas",ventas);
        model.addAttribute("generadasCount", generadasCount);
        model.addAttribute("procesadasCount", procesadasCount);
        model.addAttribute("enviadasCount", enviadasCount);
        model.addAttribute("recibidasCount", recibidasCount);
        model.addAttribute("title", "Ventas");
        model.addAttribute("content", "Venta/main");
        return "layouts/main_dashboard";
    }




    @GetMapping("/details/{id}")
    @PreAuthorize("hasAuthority('mostrar-venta')")
    public String verDetalles(@PathVariable Long id, Model model) {
        Optional<Venta> optionalVenta = ventaService.buscarPorId(id);
        if(optionalVenta.isPresent()){
            Venta venta = optionalVenta.get();
            model.addAttribute("venta", optionalVenta.get());
            model.addAttribute("productos", venta.getProductos());
            model.addAttribute("title", "Detalle Venta");
            model.addAttribute("content", "Venta/details");
        }
        return "layouts/main_dashboard";
    }

    @GetMapping("/create")
    @PreAuthorize("hasAuthority('crear-venta')")
    public String mostrarFormularioCreacion(Model model){
        model.addAttribute("VentaDTO", new VentaDTO());
        model.addAttribute("clientes", clienteService.optenerClientesActivos());
        model.addAttribute("productos",productoService.obtenerProductosVentaActivos());
        model.addAttribute("lotes",loteService.optenerLotesActivos());
        // ⬇ Solo categorías y presentaciones de productos tipo Venta
        model.addAttribute("categorias", categoriaService.obtenerCategoriasParaProductosVenta());
        model.addAttribute("presentaciones", presentacionService.obtenerPresentacionesParaProductosVenta());
        model.addAttribute("title", "Crear Venta");
        model.addAttribute("content","Venta/create");
        return "layouts/main_dashboard";
    }


    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-venta')")
    public String guardarVenta(@ModelAttribute VentaDTO ventaDTO, RedirectAttributes redirectAttrs, Model model) {
        // Validación manual: verificar que los datos necesarios no sean nulos
        boolean datosInvalidos =
                ventaDTO.getClienteId() == null ||
                        ventaDTO.getDireccion() == null ||
                        ventaDTO.getProducto() == null ||
                        ventaDTO.getProducto().isEmpty() ||
                        ventaDTO.getProducto().get(0).getProductoId() == null ||
                        ventaDTO.getProducto().get(0).getCantidad() <= 0;

        if (datosInvalidos) {
            model.addAttribute("error", "Hubo un error al guardar la venta. Faltan datos obligatorios.");
            model.addAttribute("title", "Error");
            model.addAttribute("content", "Venta/create");
            return "alerts/general_alert";
        }
        try {
            // Crear la venta
            Venta ventaCreada = ventaService.crearVenta(ventaDTO);

            return "redirect:/ventas/details/" + ventaCreada.getId();
        } catch (IllegalArgumentException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/ventas/create";
        }
    }



    @GetMapping("/procesar/{id}")
    @PreAuthorize("hasAuthority('gestionar-venta')")
    public String procesarVenta(@PathVariable("id") Long id, RedirectAttributes redirectAttributes, Model model) {
        try {
            ventaService.procesarVenta(id);
            redirectAttributes.addFlashAttribute("estadoMsg", "La venta ha sido procesada y el cliente ha sido notificado.");
            return "redirect:/ventas/details/" + id;
        } catch (IllegalAccessException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
        } catch (Exception e) {
            model.addAttribute("error", "Ha ocurrido un error inesperado al procesar la venta.");
        }

        model.addAttribute("title", "Venta");
        model.addAttribute("content", "Venta/details");
        return "alerts/general_alert";
    }

    @GetMapping("/enviar/{id}")
    @PreAuthorize("hasAuthority('gestionar-venta')")
    public String enviarVenta(@PathVariable("id") Long id, RedirectAttributes redirectAttributes, Model model) {
        try {
            ventaService.enviarVenta(id);
            redirectAttributes.addFlashAttribute("estadoMsg", "La venta ha sido enviada y se notificó al cliente.");
            return "redirect:/ventas/details/" + id;
        } catch (IllegalAccessException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
        } catch (Exception e) {
            model.addAttribute("error", "Ha ocurrido un error inesperado al enviar la venta.");
        }

        model.addAttribute("title", "Venta");
        model.addAttribute("content", "Venta/details");
        return "alerts/general_alert";
    }

    @GetMapping("/confirmar-recepcion/{id}")
    public String confirmarRecepcion(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            ventaService.recibirVenta(id);
            redirectAttributes.addFlashAttribute("estadoMsg", "¡Gracias por confirmar la recepción de tu compra!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ocurrió un error al confirmar la recepción.");
        }
        return "redirect:/consultas-venta/consultar";
    }



    @GetMapping("/cambiar-estado/{id}")
    @PreAuthorize("hasAuthority('estado-venta')")
    public String cambiarEstado(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            String mensaje = ventaService.cambiarEstado(id);
            redirectAttributes.addFlashAttribute("estadoMsg", mensaje);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("estadoMsg", "Error al cambiar el estado: " + e.getMessage());
        }
        return "redirect:/ventas/details/" + id;
    }

    @GetMapping("/enviarRecordatoriosPagos")
    @PreAuthorize("hasAuthority('Recordar-pago-venta')")
    public String enviarRecordatoriosDePagos(Model model) {
        // Llamar al servicio para enviar los correos masivos
        ventaService.enviarRecordatoriosDePagosPendientes();

        // Puedes agregar un mensaje de éxito o redirigir a otra página
        model.addAttribute("mensaje", "Los recordatorios de pago han sido enviados.");
        return "redirect:/ventas";  // Redirigir o mostrar una vista (por ejemplo, a la lista de ventas)
    }


    /*
    // Método para recordar el pago de una venta
    @GetMapping("/recordarPago/{id}")
    public String recordarPago(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ventaService.enviarRecordatorioPago(id);
            redirectAttributes.addFlashAttribute("successMessage", "Recordatorio de pago enviado con éxito.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/ventas";
    }

     */
    @GetMapping("/recordarPago/{id}")
    @PreAuthorize("hasAuthority('Recordar-pago-venta')")
    public String recordarPago(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ventaService.enviarRecordatorioPago(id);
            redirectAttributes.addFlashAttribute("successMessage", "Recordatorio de pago enviado con éxito.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/ventas";  // Redirige nuevamente a la página de ventas
    }


    /*
    @PostMapping("/store")
    public String guardarVenta(@ModelAttribute VentaDTO ventaDTO, Model model) {
        try {
            ventaService.crearVenta(ventaDTO);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "alerts/general_alert";
        }
        return "redirect:/ventas";
    }
     */

        /*
    @PostMapping("/store")
    public String guardarVenta(@ModelAttribute VentaDTO ventaDTO){
        ventaService.crearVenta(ventaDTO);
        return "redirect:/ventas";
    }
     */

    /*
    @PostMapping("/store")
    public String guardarVenta(@ModelAttribute VentaDTO ventaDTO, RedirectAttributes redirectAttrs) {
        try {
            ventaService.crearVenta(ventaDTO);
            return "redirect:/ventas";
        } catch (IllegalArgumentException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/ventas/create";
        }
    }

     */

}