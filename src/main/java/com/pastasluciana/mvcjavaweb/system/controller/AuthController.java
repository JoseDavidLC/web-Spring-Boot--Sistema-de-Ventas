package com.pastasluciana.mvcjavaweb.system.controller;

import com.pastasluciana.mvcjavaweb.system.service.CuentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private CuentaService cuentaService;

    // Muestra la página de login
    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";  // Página de login
    }

    @GetMapping("/recuperar")
    public String mostrarFormularioRecuperacion() {
        System.out.println("📩 Mostrando formulario de recuperación");
        return "auth/recuperar-contrasena"; // ruta de tu vista Thymeleaf
    }

    @PostMapping("/recuperar-contrasena")
    public String procesarRecuperacion(@RequestParam("email") String email, RedirectAttributes redirect) {
        boolean enviado = cuentaService.recuperarContrasena(email);

        if (enviado) {
            redirect.addFlashAttribute("exito", "Revisa tu correo para la nueva contraseña.");
        } else {
            redirect.addFlashAttribute("error", "El correo no está registrado.");
        }

        return "redirect:/login";
    }
}
