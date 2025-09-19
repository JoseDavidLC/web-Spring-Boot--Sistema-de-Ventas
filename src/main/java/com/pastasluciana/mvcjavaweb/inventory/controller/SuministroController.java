package com.pastasluciana.mvcjavaweb.inventory.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.pastasluciana.mvcjavaweb.inventory.dto.SuministroDTO;
import com.pastasluciana.mvcjavaweb.inventory.model.Suministro;
import com.pastasluciana.mvcjavaweb.inventory.service.CategoriaService;
import com.pastasluciana.mvcjavaweb.inventory.service.LoteService;
import com.pastasluciana.mvcjavaweb.inventory.service.MarcaService;
import com.pastasluciana.mvcjavaweb.inventory.service.PresentacionService;
import com.pastasluciana.mvcjavaweb.inventory.service.ProductoService;
import com.pastasluciana.mvcjavaweb.inventory.service.ProveedorService;
import com.pastasluciana.mvcjavaweb.inventory.service.SuministroService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/suministros")
public class SuministroController {

    @Autowired
    private SuministroService suministroService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private LoteService loteService;

    @Autowired
    private ProveedorService proveedorService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private MarcaService marcaService;

    @Autowired
    private PresentacionService presentacionService;

    @GetMapping
    @PreAuthorize("hasAuthority('ver-suministro')")
    public String  listarSuministros(Model model){
        model.addAttribute("suministros", suministroService.obtenerTodos());
        model.addAttribute("title", "Suministros");
        model.addAttribute("content", "Suministro/main");
        return "layouts/main_dashboard";
    }

    @GetMapping("/details/{id}")
    @PreAuthorize("hasAuthority('mostrar-suministro')")
    public String verDetalles(@PathVariable Long id, Model model) {
        Optional<Suministro> optionalSuministro = suministroService.buscarPorId(id);
        if(optionalSuministro.isPresent()){
            Suministro suministro = optionalSuministro.get();
            model.addAttribute("suministro", optionalSuministro.get());
            model.addAttribute("productos", suministro.getProductos());
            model.addAttribute("title", "Detalle Suministro");
            model.addAttribute("content", "Suministro/details");
        }
        return "layouts/main_dashboard";
    }


    @GetMapping("/create")
    @PreAuthorize("hasAuthority('crear-suministro')")
    public  String mostrarFormularioCreacion(Model model){
        model.addAttribute("suministroDTO" , new SuministroDTO());
        model.addAttribute("proveedores", proveedorService.optenerProveedoresActivos());
        model.addAttribute("productos", productoService.obtenerProductosActivos());
        model.addAttribute("lotes", loteService.optenerLotesActivos());
        model.addAttribute("categorias", categoriaService.optenerCategoriasActivas());
        model.addAttribute("marcas", marcaService.obtenerMarcasActivas());
        model.addAttribute("presentaciones", presentacionService.obtenerPresentacionesActivas());
        // Tipos de producto fijos
        model.addAttribute("tiposProducto", List.of("Insumo", "Venta"));
        model.addAttribute("title", "Crear Suministro");
        model.addAttribute("content","Suministro/create");
        return "layouts/main_dashboard";
    }

    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-suministro')")
    public  String guardarSuministro(@ModelAttribute SuministroDTO suministroDTO, Model model){

        // Validación manual simple (puedes adaptar según tus campos obligatorios)
        // Validación manual: proveedorId y al menos un producto con productoId y cantidad válidos
        boolean datosInvalidos =
                suministroDTO.getProveedorId() == null ||
                        suministroDTO.getProducto() == null ||
                        suministroDTO.getProducto().isEmpty() ||
                        suministroDTO.getProducto().get(0).getProductoId() == null ||
                        suministroDTO.getProducto().get(0).getCantidad() <= 0;

        if (datosInvalidos) {
            model.addAttribute("error", "Hubo un error al guardar el suministro. Faltan datos obligatorios.");
            model.addAttribute("title", "Error");
            model.addAttribute("content", "Suministro/create");
            return "alerts/general_alert";
        }

        //suministroService.crearSuministro(suministroDTO);
        Suministro suministroCreado = suministroService.crearSuministro(suministroDTO);
        return "redirect:/suministros/details/" + suministroCreado.getId();
    }

    /*
    @GetMapping("/solicitar/{id}")
    public String gestionarSuministro(@PathVariable("id") Long id, Model model) {
        try {
            suministroService.solicitarSuministro(id);
            return "redirect:/suministros/details/" + id;
        } catch (IllegalAccessException e) {
            model.addAttribute("error", e.getMessage());
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
        } catch (Exception e) {
            model.addAttribute("error", "Ha ocurrido un error inesperado.");
        }

        model.addAttribute("title", "Suministro");
        model.addAttribute("content", "Suministro/details");
        return "alerts/general_alert";
    }
     */

    @GetMapping("/solicitar/{id}")
    @PreAuthorize("hasAuthority('gestionar-suministro')")
    public String solicitarSuministro(@PathVariable("id") Long id, RedirectAttributes redirectAttributes, Model model) {
        try {
            suministroService.solicitarSuministro(id);
            redirectAttributes.addFlashAttribute("estadoMsg", "Se ha solicitado el suministro y se ha notificado al proveedor.");
            return "redirect:/suministros/details/" + id;
        } catch (IllegalAccessException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
        } catch (Exception e) {
            model.addAttribute("error", "Ha ocurrido un error inesperado.");
        }

        model.addAttribute("title", "Suministro");
        model.addAttribute("content", "Suministro/details");
        return "alerts/general_alert";
    }



    @GetMapping("/procesar/{id}")
    @PreAuthorize("hasAuthority('gestionar-suministro')")
    public String procesarSuministro(@PathVariable("id") Long id,RedirectAttributes redirectAttributes ,Model model) {
        try {
            suministroService.procesarSuministro(id);
            redirectAttributes.addFlashAttribute("estadoMsg", "Se ha procesado la orden de suministro y se ha notificado al proveedor.");
            return "redirect:/suministros/details/" + id;
        } catch (IllegalAccessException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
        } catch (Exception e) {
            model.addAttribute("error", "Ha ocurrido un error inesperado al procesar el suministro.");
        }

        model.addAttribute("title", "Suministro");
        model.addAttribute("content", "Suministro/details");
        return "alerts/general_alert";
    }

    @GetMapping("/cambiar-estado/{id}")
    @PreAuthorize("hasAuthority('estado-suministro')")
    public String cambiarEstado(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            String mensaje = suministroService.cambiarEstado(id);
            redirectAttributes.addFlashAttribute("estadoMsg", mensaje);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("estadoMsg", "Error al cambiar el estado: " + e.getMessage());
        }
        return "redirect:/suministros/details/" + id;
    }

    // Eliminar suministro (opcional)
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-suministro')")
    public String eliminarSuministro(@PathVariable Long id, Model model) {
        try {
            suministroService.eliminar(id);
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("suministros", suministroService.obtenerTodos());
            model.addAttribute("title", "Suministros");
            model.addAttribute("content", "suministros/main");
            return "alerts/general_alert"; // Página de error o alerta
        } catch (Exception e) {
            model.addAttribute("error", "Ha ocurrido un error al intentar eliminar el suministro.");
            model.addAttribute("suministros", suministroService.obtenerTodos());
            model.addAttribute("title", "Suministros");
            model.addAttribute("content", "suministros/main");
            return "alerts/general_alert";
        }

        return "redirect:/suministros"; // Redirigir después de eliminar con éxito
    }




}
