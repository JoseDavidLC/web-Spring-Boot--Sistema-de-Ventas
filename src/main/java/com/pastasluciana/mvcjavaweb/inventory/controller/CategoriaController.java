package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Categoria;
import com.pastasluciana.mvcjavaweb.inventory.model.Caracteristica;
import com.pastasluciana.mvcjavaweb.inventory.service.CategoriaService;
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
@RequestMapping("/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    // Listar categorías
    @GetMapping
    @PreAuthorize("hasAuthority('ver-categoria')")
    public String listCategorias(Model model) {
        model.addAttribute("categorias", categoriaService.findAll());
        model.addAttribute("title", "Categorías");
        model.addAttribute("content", "Categoria/main");
        return "layouts/main_dashboard";
    }

    // Mostrar formulario para crear una categoría
    @GetMapping("/create")
    @PreAuthorize("hasAuthority('crear-categoria')")
    public String createCategoriaForm(Model model) {
        model.addAttribute("caracteristica", new Caracteristica());
        model.addAttribute("title", "Crear Categoría");
        model.addAttribute("content", "Categoria/create");
        return "layouts/main_dashboard";
    }

    // Guardar una nueva categoría
    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-categoria')")
    public String storeCategoria(@ModelAttribute Caracteristica caracteristica) {
        categoriaService.save(caracteristica);
        return "redirect:/categorias";
    }

    // Mostrar formulario para editar una categoría
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAuthority('editar-categoria')")
    public String editCategoriaForm(@PathVariable Long id, Model model) {
        Optional<Categoria> optionalCategoria = categoriaService.findById(id);
        if (optionalCategoria.isPresent()) {
            model.addAttribute("categoria", optionalCategoria.get());
            model.addAttribute("title", "Editar Categoría");
            model.addAttribute("content", "Categoria/edit");
            return "layouts/main_dashboard";
        }
        return "redirect:/categorias";
    }

    // Actualizar una categoría
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('editar-categoria')")
    public String updateCategoria(@PathVariable Long id, @ModelAttribute Caracteristica caracteristica) {
        categoriaService.updateCategoria(id, caracteristica);
        return "redirect:/categorias";
    }

    // Eliminar una categoría
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-categoria')")
    public String deleteCategoria(@PathVariable Long id, Model model) {
        try {
            categoriaService.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Esta categoría no se puede eliminar porque tiene registros asociados.");
            model.addAttribute("categorias", categoriaService.findAll());
            model.addAttribute("title", "Categorías");
            model.addAttribute("content", "Categoria/main");
            return "alerts/general_alert";
        }
        return "redirect:/categorias";
    }

    // Cambiar estado de la categoría (activo/inactivo)
    @PostMapping("/toggle-status/{id}")
    @PreAuthorize("hasAuthority('estado-categoria')")
    public String toggleCategoriaStatus(@PathVariable Long id) {
        categoriaService.cambiarEstado(id);
        return "redirect:/categorias";
    }

    @PostMapping("/api/store")
    @ResponseBody
    @PreAuthorize("hasAuthority('crear-categoria')")
    public ResponseEntity<?> crearCategoriaDesdeProducto(@RequestBody Map<String, String> datos) {
        try {
            Caracteristica caracteristica = new Caracteristica();
            caracteristica.setNombre(datos.get("nombre"));
            caracteristica.setDescripcion(datos.get("descripcion"));
            caracteristica.setEstado(Boolean.parseBoolean(datos.get("estado")));

            Categoria nuevaCategoria = categoriaService.save(caracteristica);

            return ResponseEntity.ok(nuevaCategoria); // Devuelve el objeto creado como JSON
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al crear categoría");
        }
    }

}
