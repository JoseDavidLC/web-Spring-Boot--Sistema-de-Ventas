package com.pastasluciana.mvcjavaweb.system.controller;

import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import com.pastasluciana.mvcjavaweb.system.service.CuentaService;
import com.pastasluciana.mvcjavaweb.system.service.RoleService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/perfil")
public class PerfilController {

    @Autowired
    private CuentaService cuentaService;

    @Autowired
    private RoleService roleService;

    // Mostrar perfil del usuario logueado
    @GetMapping
    @PreAuthorize("hasAuthority('ver-perfil')")
    public String verPerfil(Authentication authentication, Model model) {
        String email = authentication.getName();
        Cuenta cuenta = cuentaService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada con email: " + email));

        model.addAttribute("cuenta", cuenta);
        model.addAttribute("title", "Mi Perfil");
        model.addAttribute("content", "Perfil/ver");
        return "layouts/main_dashboard";
    }

    // Formulario para editar el perfil
    @GetMapping("/edit")
    @PreAuthorize("hasAuthority('editar-perfil')")
    public String editarPerfilForm(Authentication authentication, Model model) {
        String email = authentication.getName();
        Cuenta cuenta = cuentaService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada con email: " + email));

        model.addAttribute("cuenta", cuenta);
        model.addAttribute("roles", roleService.findAllRoles()); // Por si quieres mostrar el rol
        model.addAttribute("title", "Editar Perfil");
        model.addAttribute("content", "Perfil/edit");
        return "layouts/main_dashboard";
    }




    @PostMapping("/update")
    @PreAuthorize("hasAuthority('editar-perfil')")
    public String actualizarPerfil(@ModelAttribute Cuenta cuentaActualizada, Authentication authentication, HttpServletRequest request, HttpServletResponse response, RedirectAttributes redirectAttributes) {
        String email = authentication.getName();
        Cuenta cuentaExistente = cuentaService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada con email: " + email));

        // Actualiza la cuenta
        cuentaService.actualizarPerfil(cuentaExistente.getId(), cuentaActualizada, request, response, authentication);

        // Si se actualizó el correo o la contraseña, redirigimos al login
        redirectAttributes.addFlashAttribute("mensaje", "Tu contraseña ha sido actualizada. Por favor, inicia sesión nuevamente.");
        return "redirect:/perfil";
    }




}
