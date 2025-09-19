package com.pastasluciana.mvcjavaweb.system.controller;


import com.pastasluciana.mvcjavaweb.system.Repository.AuthenticationFacade;
import com.pastasluciana.mvcjavaweb.system.Repository.PermisoRepository;
import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import com.pastasluciana.mvcjavaweb.system.model.Role;
import com.pastasluciana.mvcjavaweb.system.service.RoleService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/roles")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermisoRepository permisoRepository;

    // Listar roles
    @GetMapping
    @PreAuthorize("hasAuthority('ver-role')")
    public String listRoles(Model model) {
        model.addAttribute("roles", roleService.findAllRoles());
        model.addAttribute("title", "Roles");
        model.addAttribute("content", "Rol/main");
        return "layouts/main_dashboard";
    }

    @GetMapping("/info-rol/{id}")
    @PreAuthorize("hasAuthority('dellates-role')")
    public  String detallesRol(@PathVariable Long id, Model model){
        Optional<Role> optionalRole = roleService.findRoleById(id);
        if (optionalRole.isPresent()){
            Role role = optionalRole.get();
            model.addAttribute("roles", optionalRole.get());
            model.addAttribute("cuentas", role.getCuentas());
            model.addAttribute("title", "Detalles del Rol");
            model.addAttribute("content", "Rol/detail");
        }
        return "layouts/main_dashboard";
    }

    // Mostrar formulario para crear un rol
    @GetMapping("/create")  ///roles/create
    @PreAuthorize("hasAuthority('crear-role')")
    public String createRoleForm(Model model) {
        model.addAttribute("role", new Role());
        model.addAttribute("permisos", permisoRepository.findAll());
        model.addAttribute("title", "Crear Rol");
        model.addAttribute("content", "Rol/create");
        return "layouts/main_dashboard";
    }

    // Guardar un nuevo rol
    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-role')")
    public String storeRole(@RequestParam String nombre, @RequestParam(required = false) List<Long> permisos) {
        roleService.createRole(nombre, permisos != null ? permisos : List.of());
        return "redirect:/roles";
    }

    // Mostrar formulario para editar un rol
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAuthority('editar-role')")
    public String editRoleForm(@PathVariable Long id, Model model) {
        Optional<Role> optionalRole = roleService.findRoleById(id);
        if (optionalRole.isPresent()) {
            model.addAttribute("role", optionalRole.get());
            model.addAttribute("permisos", permisoRepository.findAll());
            model.addAttribute("title", "Editar Rol");
            model.addAttribute("content", "Rol/edit");
            return "layouts/main_dashboard";
        }
        return "redirect:/roles";
    }

    // Actualizar un rol
    /*
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('editar-role')")
    public String updateRole(@PathVariable Long id, @RequestParam String nombre, @RequestParam(required = false) List<Long> permisos) {
        roleService.updateRole(id, nombre, permisos != null ? permisos : List.of());
        return "redirect:/roles";
    }
     */

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('editar-role')")
    public String updateRole(
            @PathVariable Long id,
            @RequestParam String nombre,
            @RequestParam(required = false) List<Long> permisos,
            HttpServletRequest request,
            Model model
    ) {
        roleService.updateRole(id, nombre, permisos != null ? permisos : List.of());

        // Verificar si el usuario actual está usando este rol
        Cuenta cuentaActual = authenticationFacade.getCurrentUser();
        Long rolActualId = cuentaActual.getRol().getId();

        if (rolActualId.equals(id)) {
            // Cerrar sesión automáticamente
            request.getSession().invalidate();
            model.addAttribute("message", "Tu sesión se cerró porque tu rol ha sido modificado.");
            return "redirect:/login?sessionExpired=true"; // o mostrar un mensaje personalizado
        }

        return "redirect:/roles";
    }




    @Autowired
    private AuthenticationFacade authenticationFacade; // Interfaz personalizada

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-role')")
    public String deleteRole(@PathVariable Long id, Model model) {
        try {
            // Obtener el rol del usuario actualmente autenticado
            Cuenta cuentaActual = authenticationFacade.getCurrentUser();
            Long rolActualId = cuentaActual.getRol().getId();

            if (rolActualId.equals(id)) {
                model.addAttribute("error", "No puedes eliminar el rol vinculado a la sesión actual.");
                model.addAttribute("roles", roleService.findAllRoles());
                model.addAttribute("title", "Roles");
                model.addAttribute("content", "Rol/main");
                return "alerts/general_alert";
            }

            roleService.deleteRole(id);

        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Este rol no se puede eliminar porque está vinculado con cuentas.");
            model.addAttribute("roles", roleService.findAllRoles());
            model.addAttribute("title", "Roles");
            model.addAttribute("content", "Rol/main");
            return "alerts/general_alert";
        }
        return "redirect:/roles";
    }

    // Eliminar un rol
    /*
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-role')")
    public String deleteRole(@PathVariable Long id, Model model) {
        try {
            roleService.deleteRole(id); // Aquí se eliminará el rol si no está vinculado a cuentas
        } catch (DataIntegrityViolationException e) {
            // Si el rol está vinculado a cuentas, mostraremos el error en el modelo.
            model.addAttribute("error", "Este rol no se puede eliminar porque está vinculado con cuentas.");
            model.addAttribute("roles", roleService.findAllRoles());
            model.addAttribute("title", "Roles");
            model.addAttribute("content", "Rol/main");
            return "alerts/general_alert"; // Mustra el modal
        }
        return "redirect:/roles"; // Si no hay errores, redirigir a la lista de roles
    }
     */

}

    /*
    // Eliminar un rol
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-role')")
    public String deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return "redirect:/roles";
    }
    */
