package com.pastasluciana.mvcjavaweb.system.controller;

import com.pastasluciana.mvcjavaweb.system.Repository.AuthenticationFacade;
import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import com.pastasluciana.mvcjavaweb.system.service.EmpleadoService;
import com.pastasluciana.mvcjavaweb.system.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Controller
@RequestMapping("/empleados")
public class EmpleadoController {

    @Autowired
    private EmpleadoService empleadoService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private AuthenticationFacade authenticationFacade; // Interfaz personalizada

    // Listar empleados
    @GetMapping
    @PreAuthorize("hasAuthority('ver-user')")
    public String listEmpleados(Model model) {
        model.addAttribute("empleados", empleadoService.findAll());
        model.addAttribute("title", "Empleados");
        model.addAttribute("content", "Empleado/main");
        return "layouts/main_dashboard";
    }

    // Mostrar formulario de creación
    @GetMapping("/create")
    @PreAuthorize("hasAuthority('crear-user')")
    public String createEmpleadoForm(Model model) {
        Empleado empleado = new Empleado();
        empleado.setCuenta(new Cuenta());

        model.addAttribute("empleado", empleado);
        model.addAttribute("roles", roleService.findAllRoles());
        model.addAttribute("title", "Crear Empleado");
        model.addAttribute("content", "Empleado/create");
        return "layouts/main_dashboard";
    }

    // Guardar nuevo empleado
    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-user')")
    public String storeEmpleado(@ModelAttribute Empleado empleado) {
        empleadoService.save(empleado);
        return "redirect:/empleados";
    }


    // Mostrar formulario de edición
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAuthority('editar-user')")
    public String editEmpleadoForm(@PathVariable Long id, Model model) {
        Optional<Empleado> empleadoOpt = empleadoService.findById(id);
        if (empleadoOpt.isPresent()) {
            model.addAttribute("empleado", empleadoOpt.get());
            model.addAttribute("roles", roleService.findAllRoles());
            model.addAttribute("title", "Editar Empleado");
            model.addAttribute("content", "Empleado/edit");
            return "layouts/main_dashboard";
        }
        return "redirect:/empleados";
    }

    // Actualizar empleado y cuenta
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('editar-user')")
    public String updateEmpleado(@PathVariable Long id, @ModelAttribute Empleado empleado) {
        empleadoService.updateEmpleado(id, empleado);
        return "redirect:/empleados";
    }



    // Cambiar estado (activar/desactivar cuenta)
    @PostMapping("/estado/{id}")
    @PreAuthorize("hasAuthority('estado-user')")
    public String cambiarEstado(@PathVariable Long id) {
        empleadoService.cambiarEstado(id);
        return "redirect:/empleados";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-user')")
    public String deleteEmpleado(@PathVariable Long id, Model model) {
        try {
            // Obtener el empleado actual según el usuario autenticado
            Cuenta cuentaActual = authenticationFacade.getCurrentUser();
            Empleado empleadoActual = empleadoService.findByCuentaId(cuentaActual.getId())
                    .orElse(null);

            // Si el empleado actual existe y coincide con el id que se quiere eliminar, bloquear la eliminación
            if (empleadoActual != null && empleadoActual.getId().equals(id)) {
                model.addAttribute("error", "No puedes eliminar el empleado vinculado a la sesión actual.");
                model.addAttribute("empleados", empleadoService.findAll());
                model.addAttribute("title", "Empleados");
                model.addAttribute("content", "Empleado/main");
                return "alerts/general_alert";
            }

            empleadoService.deleteById(id);

        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Este empleado no se puede eliminar porque está relacionado.");
            model.addAttribute("empleados", empleadoService.findAll());
            model.addAttribute("title", "Empleados");
            model.addAttribute("content", "Empleado/main");
            return "alerts/general_alert";
        }
        return "redirect:/empleados";
    }


    /*
    // Eliminar empleado
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-user')")
    public String deleteEmpleado(@PathVariable Long id, Model model) {
        try {
            empleadoService.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Este empleado no se puede eliminar porque está relacionado.");
            model.addAttribute("empleados", empleadoService.findAll());
            model.addAttribute("title", "Empleados");
            model.addAttribute("content", "Empleado/main");
            return "alerts/general_alert";
        }
        return "redirect:/empleados";
    }
     */
}
