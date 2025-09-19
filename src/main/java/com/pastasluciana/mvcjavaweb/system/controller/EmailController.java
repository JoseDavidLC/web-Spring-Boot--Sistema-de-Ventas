package com.pastasluciana.mvcjavaweb.system.controller;

import com.pastasluciana.mvcjavaweb.system.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmailController {

    @Autowired
    private EmailService emailService;

    @GetMapping("/enviar-correo")
    public String enviarCorreo(@RequestParam String para) {
        emailService.enviarCorreo(para, "¡Bienvenido!", "Gracias por registrarte en nuestra aplicación.");
        return "Correo enviado a " + para;
        // Prueba en tu navegador:
        //http://localhost:8080/enviar-correo?para=lopezcastillojosedavid678@gmail.com
    }
}