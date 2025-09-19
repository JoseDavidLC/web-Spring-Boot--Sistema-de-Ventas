package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Marca;
import com.pastasluciana.mvcjavaweb.inventory.model.Caracteristica;
import com.pastasluciana.mvcjavaweb.inventory.service.MarcaService;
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
@RequestMapping("/marcas")
public class MarcaController {

    @Autowired
    private MarcaService marcaService;

    @GetMapping
    @PreAuthorize("hasAuthority('ver-marca')")
    public String listMarcas(Model model) {
        model.addAttribute("marcas", marcaService.findAll());
        model.addAttribute("title", "Marcas");
        model.addAttribute("content", "Marca/main");
        return "layouts/main_dashboard";
    }

    @GetMapping("/create")
    @PreAuthorize("hasAuthority('crear-marca')")
    public String createMarcaForm(Model model) {
        model.addAttribute("caracteristica", new Caracteristica());
        model.addAttribute("title", "Crear Marca");
        model.addAttribute("content", "Marca/create");
        return "layouts/main_dashboard";
    }

    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-marca')")
    public String storeMarca(@ModelAttribute Caracteristica caracteristica) {
        marcaService.save(caracteristica);
        return "redirect:/marcas";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAuthority('editar-marca')")
    public String editMarcaForm(@PathVariable Long id, Model model) {
        Optional<Marca> optionalMarca = marcaService.findById(id);
        if (optionalMarca.isPresent()) {
            model.addAttribute("marca", optionalMarca.get());
            model.addAttribute("title", "Editar Marca");
            model.addAttribute("content", "Marca/edit");
            return "layouts/main_dashboard";
        }
        return "redirect:/marcas";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('editar-marca')")
    public String updateMarca(@PathVariable Long id, @ModelAttribute Caracteristica caracteristica) {
        marcaService.updateMarca(id, caracteristica);
        return "redirect:/marcas";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-marca')")
    public String deleteMarca(@PathVariable Long id, Model model) {
        try {
            marcaService.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Esta marca no se puede eliminar porque tiene registros asociados.");
            model.addAttribute("marcas", marcaService.findAll());
            model.addAttribute("title", "Marcas");
            model.addAttribute("content", "Marca/main");
            return "alerts/general_alert";
        }
        return "redirect:/marcas";
    }

    @PostMapping("/toggle-status/{id}")
    @PreAuthorize("hasAuthority('estado-marca')")
    public String toggleMarcaStatus(@PathVariable Long id) {
        marcaService.cambiarEstado(id);
        return "redirect:/marcas";
    }

    @PostMapping("/api/store")
    @PreAuthorize("hasAuthority('crear-marca')")
    @ResponseBody
    public ResponseEntity<?> crearMarcaDesdeProducto(@RequestBody Map<String, String> datos) {
        try {
            Caracteristica caracteristica = new Caracteristica();
            caracteristica.setNombre(datos.get("nombre"));
            caracteristica.setDescripcion(datos.get("descripcion"));
            caracteristica.setEstado(Boolean.parseBoolean(datos.get("estado")));

            Marca nuevaMarca = marcaService.save(caracteristica);

            return ResponseEntity.ok(nuevaMarca);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al crear marca");
        }
    }

}
