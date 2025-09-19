package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Presentacion;
import com.pastasluciana.mvcjavaweb.inventory.model.Caracteristica;
import com.pastasluciana.mvcjavaweb.inventory.service.PresentacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/presentaciones")
public class PresentacionController {

    @Autowired
    private PresentacionService presentacionService;

    @GetMapping
    @PreAuthorize("hasAuthority('ver-presentacione')")
    public String listPresentaciones(Model model) {
        model.addAttribute("presentaciones", presentacionService.findAll());
        model.addAttribute("title", "Presentaciones");
        model.addAttribute("content", "Presentacion/main");
        return "layouts/main_dashboard";
    }

    @GetMapping("/create")
    @PreAuthorize("hasAuthority('crear-presentacione')")
    public String createPresentacionForm(Model model) {
        model.addAttribute("caracteristica", new Caracteristica());
        model.addAttribute("title", "Crear Presentación");
        model.addAttribute("content", "Presentacion/create");
        return "layouts/main_dashboard";
    }

    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-presentacione')")
    public String storePresentacion(@ModelAttribute Caracteristica caracteristica) {
        presentacionService.save(caracteristica);
        return "redirect:/presentaciones";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAuthority('editar-presentacione')")
    public String editPresentacionForm(@PathVariable Long id, Model model) {
        Optional<Presentacion> optionalPresentacion = presentacionService.findById(id);
        if (optionalPresentacion.isPresent()) {
            model.addAttribute("presentacion", optionalPresentacion.get());
            model.addAttribute("title", "Editar Presentación");
            model.addAttribute("content", "Presentacion/edit");
            return "layouts/main_dashboard";
        }
        return "redirect:/presentaciones";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('editar-presentacione')")
    public String updatePresentacion(@PathVariable Long id, @ModelAttribute Caracteristica caracteristica) {
        presentacionService.updatePresentacion(id, caracteristica);
        return "redirect:/presentaciones";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-presentacione')")
    public String deletePresentacion(@PathVariable Long id, Model model) {
        try {
            presentacionService.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Esta presentación no se puede eliminar porque tiene registros asociados.");
            model.addAttribute("presentaciones", presentacionService.findAll());
            model.addAttribute("title", "Presentaciones");
            model.addAttribute("content", "Presentacion/main");
            return "alerts/general_alert";
        }
        return "redirect:/presentaciones";
    }

    @PostMapping("/toggle-status/{id}")
    @PreAuthorize("hasAuthority('estado-presentacion')")
    public String togglePresentacionStatus(@PathVariable Long id) {
        presentacionService.cambiarEstado(id);
        return "redirect:/presentaciones";
    }

    @PostMapping("/api/store")
    @PreAuthorize("hasAuthority('crear-presentacione')")
    @ResponseBody
    public ResponseEntity<?> crearPresentacionDesdeProducto(@RequestBody Map<String, String> datos) {
        try {
            Caracteristica caracteristica = new Caracteristica();
            caracteristica.setNombre(datos.get("nombre"));
            caracteristica.setDescripcion(datos.get("descripcion"));
            caracteristica.setEstado(Boolean.parseBoolean(datos.get("estado")));

            Presentacion nuevaPresentacion = presentacionService.save(caracteristica);

            return ResponseEntity.ok(nuevaPresentacion);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al crear presentación");
        }
    }

}
