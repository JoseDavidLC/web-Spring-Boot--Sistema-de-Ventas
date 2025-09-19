package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.dto.LoteRequest;
import com.pastasluciana.mvcjavaweb.inventory.model.Lote;
import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import com.pastasluciana.mvcjavaweb.inventory.repository.ProductoRepository;
import com.pastasluciana.mvcjavaweb.inventory.service.LoteService;
import com.pastasluciana.mvcjavaweb.inventory.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequestMapping("/lotes")
public class LoteController {

    @Autowired
    private LoteService loteService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private ProductoRepository productoRepository;

    // Listar lotes
    @GetMapping
    @PreAuthorize("hasAuthority('ver-lote')")
    public String listarLotes(Model model) {
        model.addAttribute("lotes", loteService.listarTodos());
        model.addAttribute("title", "Lotes");
        model.addAttribute("content", "Lote/main");
        return "layouts/main_dashboard";
    }

    // Mostrar formulario para crear lote
    @GetMapping("/create")
    @PreAuthorize("hasAuthority('crear-lote')")
    public String formularioCrear(Model model) {
        model.addAttribute("lote", new Lote());
        model.addAttribute("productos", productoService.obtenerProductosActivos());
        model.addAttribute("title", "Crear Lote");
        model.addAttribute("content", "Lote/create");
        return "layouts/main_dashboard";
    }

    // Guardar lote
    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-lote')")
    public String guardarLote(@ModelAttribute Lote lote) {
        loteService.crearLote(lote);
        return "redirect:/lotes";
    }

    // Mostrar formulario para editar lote
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAuthority('editar-lote')")
    public String formularioEditar(@PathVariable Long id, Model model) {
        Optional<Lote> optionalLote = loteService.buscarPorId(id);

        if (optionalLote.isPresent()) {
            if (loteService.tieneRegistrosAsociados(id)) {
                model.addAttribute("error", "Este lote no se puede editar porque tiene registros asociados en suministros o ventas o salida de insumo.");
                model.addAttribute("lotes", loteService.listarTodos());
                model.addAttribute("title", "Lotes");
                model.addAttribute("content", "Lote/main");
                return "alerts/general_alert";
            }

            model.addAttribute("lote", optionalLote.get());
            model.addAttribute("productos", productoService.obtenerProductosActivos());
            model.addAttribute("title", "Editar Lote");
            model.addAttribute("content", "Lote/edit");
            return "layouts/main_dashboard";
        }

        return "redirect:/lotes";
    }

    // Actualizar lote
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('editar-lote')")
    public String actualizarLote(@PathVariable Long id, @ModelAttribute Lote lote) {
        loteService.actualizarLote(id, lote);
        return "redirect:/lotes";
    }

    // Eliminar lote
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-lote')")
    public String eliminarLote(@PathVariable Long id, Model model) {
        try {
            loteService.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Este lote no se puede eliminar porque tiene registros asociados.");
            model.addAttribute("lotes", loteService.listarTodos());
            model.addAttribute("title", "Lotes");
            model.addAttribute("content", "Lote/main");
            return "alerts/general_alert";
        }
        return "redirect:/lotes";
    }

    // Cambiar estado del lote
    @PostMapping("/toggle-status/{id}")
    @PreAuthorize("hasAuthority('estado-lote')")
    public String cambiarEstado(@PathVariable Long id, Model model) {
        try {
            loteService.cambiarEstado(id);
        } catch (IllegalStateException e) {
            // Pasamos el mensaje de error al modelo para ser utilizado en la vista
            model.addAttribute("error", e.getMessage());
            return "alerts/general_alert";  // Redirige a la vista de alerta
        }
        return "redirect:/lotes";  // Si todo fue bien, redirigir a la lista de lotes
    }




    // Cambiar estado del lote
    /*
    @PostMapping("/toggle-status/{id}")
    @PreAuthorize("hasAuthority('estado-lote')")
    public String cambiarEstado(@PathVariable Long id) {
        loteService.cambiarEstado(id);
        return "redirect:/lotes";
    }
     */

        /*
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAuthority('editar-lote')")
    public String formularioEditar(@PathVariable Long id, Model model) {
        Optional<Lote> optionalLote = loteService.buscarPorId(id);
        if (optionalLote.isPresent()) {
            model.addAttribute("lote", optionalLote.get());
            model.addAttribute("productos", productoService.obtenerProductosActivos());
            model.addAttribute("title", "Editar Lote");
            model.addAttribute("content", "Lote/edit");
            return "layouts/main_dashboard";
        }
        return "redirect:/lotes";
    }
     */
}


