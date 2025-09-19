package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.dto.InsumoDTO;
import com.pastasluciana.mvcjavaweb.inventory.dto.SuministroDTO;
import com.pastasluciana.mvcjavaweb.inventory.model.Insumo;
import com.pastasluciana.mvcjavaweb.inventory.model.Suministro;
import com.pastasluciana.mvcjavaweb.inventory.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/insumos")
public class InsumoController {

    @Autowired
    private InsumoService insumoService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private LoteService loteService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private MarcaService marcaService;

    @Autowired
    private PresentacionService presentacionService;

    @GetMapping
    @PreAuthorize("hasAuthority('ver-insumo')")
    public String listarVentas(Model model){
        model.addAttribute("insumos",insumoService.obtenerTodos());
        model.addAttribute("title", "Insumos");
        model.addAttribute("content", "Insumo/main");
        return "layouts/main_dashboard";
    }

    @GetMapping("create")
    @PreAuthorize("hasAuthority('crear-insumo')")
    public String mostrarFormularioCreacion(Model model){
        model.addAttribute("insumoDTO" , new InsumoDTO());
        model.addAttribute("productos", productoService.obtenerProductosInsumoActivos());
        model.addAttribute("lotes", loteService.optenerLotesActivos());
        // ⬇ Solo categorías, marcas y presentaciones de productos tipo insumo
        model.addAttribute("categorias", categoriaService.obtenerCategoriasParaProductosInsumo());
        model.addAttribute("presentaciones", presentacionService.obtenerPresentacionesParaProductosInsumo());
        model.addAttribute("marcas", marcaService.obtenerMarcasParaProductosInsumo());
        model.addAttribute("title", "Crear Salida Insumo");
        model.addAttribute("content","Insumo/create");
        return "layouts/main_dashboard";
    }

    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-insumo')")
    public  String guardarSalidaInsumo(@ModelAttribute InsumoDTO insumoDTO, RedirectAttributes redirectAttrs, Model model){

        boolean datosInvalidos =
                insumoDTO.getTotal() == null ||
                        insumoDTO.getProducto() == null ||
                        insumoDTO.getProducto().isEmpty() ||
                        insumoDTO.getProducto().get(0).getProductoId() == null ||
                        insumoDTO.getProducto().get(0).getLoteId() == null ||
                        insumoDTO.getProducto().get(0).getCantidad() <= 0;

        if (datosInvalidos) {
            model.addAttribute("error", "Hubo un error al guardar la salida de insumo. Faltan datos obligatorios.");
            model.addAttribute("title", "Error");
            model.addAttribute("content", "Insumo/create");
            return "alerts/general_alert";
        }
        try {
            Insumo insumoCreado = insumoService.crearInsumo(insumoDTO);
            //insumoService.crearInsumo(insumoDTO);
            return "redirect:/insumos/details/" + insumoCreado.getId();
        } catch (IllegalArgumentException e){
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/insumos/create";
        }
    }


    @GetMapping("/details/{id}")
    @PreAuthorize("hasAuthority('mostrar-insumo')")
    public String verDetalles(@PathVariable Long id, Model model) {
        Optional<Insumo> optionalInsumo = insumoService.buscarPorId(id);
        if(optionalInsumo.isPresent()){
            Insumo insumo = optionalInsumo.get();
            model.addAttribute("insumo", optionalInsumo.get());
            model.addAttribute("productos", insumo.getProductos());
            model.addAttribute("title", "Detalle Insumo");
            model.addAttribute("content", "Insumo/details");
        }
        return "layouts/main_dashboard";
    }

    @GetMapping("/cambiarEstado/{id}")
    @PreAuthorize("hasAuthority('estado-insumo')")
    public String cambiarEstado(@PathVariable Long id, RedirectAttributes redirectAttrs, Model model) {
        try {
            // Cambiar el estado del insumo a través del servicio
            String mensaje = insumoService.cambiarEstado(id);
            redirectAttrs.addFlashAttribute("success", mensaje);
        } catch (IllegalStateException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/insumos/details/" + id;  // Redirigir al detalle del insumo
    }

}
