package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import com.pastasluciana.mvcjavaweb.inventory.model.Proveedor;
import com.pastasluciana.mvcjavaweb.inventory.service.ProveedorService;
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
@RequestMapping("/proveedores")
public class ProveedorController {

    @Autowired
    private ProveedorService proveedorService;

    // Listar proveedores
    @GetMapping
    @PreAuthorize("hasAuthority('ver-proveedore')")
    public String listProveedores(Model model) {
        model.addAttribute("proveedores", proveedorService.findAll());
        model.addAttribute("title", "Proveedores");
        model.addAttribute("content", "Proveedor/main");
        return "layouts/main_dashboard";
    }

    // Mostrar formulario para crear un proveedor
    @GetMapping("/create")
    @PreAuthorize("hasAuthority('crear-proveedore')")
    public String createProveedorForm(Model model) {
        model.addAttribute("datosPersona", new DatosPersona());
        model.addAttribute("title", "Crear Proveedor");
        model.addAttribute("content", "Proveedor/create");
        return "layouts/main_dashboard";
    }

    // Guardar un nuevo proveedor
    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-proveedore')")
    public String storeProveedor(@ModelAttribute DatosPersona datosPersona) {
        proveedorService.save(datosPersona);
        return "redirect:/proveedores";
    }

    // Mostrar formulario para editar un proveedor
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAuthority('editar-proveedore')")
    public String editProveedorForm(@PathVariable Long id, Model model) {
        Optional<Proveedor> optionalProveedor = proveedorService.findById(id);
        if (optionalProveedor.isPresent()) {
            model.addAttribute("proveedor", optionalProveedor.get());
            model.addAttribute("title", "Editar Proveedor");
            model.addAttribute("content", "Proveedor/edit");
            return "layouts/main_dashboard";
        }
        return "redirect:/proveedores";
    }

    // Actualizar un proveedor
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('editar-proveedore')")
    public String updateProveedor(@PathVariable Long id, @ModelAttribute DatosPersona datosPersona) {
        proveedorService.updateProveedor(id, datosPersona);
        return "redirect:/proveedores";
    }

    // Eliminar un proveedor
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-proveedore')")
    public String deleteProveedor(@PathVariable Long id, Model model) {
        try {
            proveedorService.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Este proveedor no se puede eliminar porque tiene registros asociados.");
            model.addAttribute("proveedores", proveedorService.findAll());
            model.addAttribute("title", "Proveedores");
            model.addAttribute("content", "Proveedor/main");
            return "alerts/general_alert";
        }
        return "redirect:/proveedores";
    }

    // Cambiar estado del proveedor (activo/inactivo)
    @PostMapping("/toggle-status/{id}")
    @PreAuthorize("hasAuthority('estado-proveedore')")
    public String toggleProveedorStatus(@PathVariable Long id) {
        proveedorService.cambiarEstado(id);
        return "redirect:/proveedores";
    }

    @PostMapping("/api/store")
    @ResponseBody
    @PreAuthorize("hasAuthority('crear-proveedore')")
    public ResponseEntity<?> crearProveedorDesdeFormulario(@RequestBody Map<String, String> datos) {
        try {
            DatosPersona persona = new DatosPersona();
            persona.setNumeroDocumento(datos.get("numeroDocumento"));
            persona.setTipoDocumento(datos.get("tipoDocumento"));
            persona.setRazonSocial(datos.get("razonSocial"));
            persona.setEmail(datos.get("email"));
            persona.setDireccion(datos.get("direccion"));
            persona.setNumeroCelular(datos.get("numeroCelular"));
            persona.setTipoPersona(datos.get("tipoPersona"));
            persona.setDepartamento(datos.get("departamento"));
            persona.setCiudad(datos.get("ciudad"));
            persona.setEstado(true);

            Proveedor nuevoProveedor = proveedorService.save(persona); // Asume que usas proveedorService con save(DatosPersona)

            return ResponseEntity.ok(nuevoProveedor);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al crear proveedor");
        }
    }

}
