package com.pastasluciana.mvcjavaweb.sale.controller;

import com.pastasluciana.mvcjavaweb.sale.model.RegistroPago;
import com.pastasluciana.mvcjavaweb.sale.service.RegistroPagoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Optional;

@Controller
@RequestMapping("/registro-pago")
public class RegistroPagoController {

    @Autowired
    private RegistroPagoService registroPagoService;

    @PostMapping("/crear")
    @PreAuthorize("hasAuthority('gestionar-pago-venta')")
    public String registrarPago(@RequestParam Long ventaId,
                                @RequestParam BigDecimal abono,
                                @RequestParam String descripcion,
                                RedirectAttributes redirectAttributes) {
        try {
            registroPagoService.crearPago(ventaId, abono, descripcion);
            redirectAttributes.addFlashAttribute("estadoMsg", "Abono registrado con éxito.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/ventas/details/" + ventaId;
    }



    @PostMapping("/cambiar-estado/{id}")
    @PreAuthorize("hasAuthority('gestionar-pago-venta')")
    public String cambiarEstadoPago(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            RegistroPago pago = registroPagoService.cambiarEstadoPago(id);
            redirectAttributes.addFlashAttribute("estadoMsg", "Estado del abono actualizado.");
            return "redirect:/ventas/details/" + pago.getVenta().getId();
        } catch (IllegalArgumentException e) {
            // Intenta recuperar el ID de la venta si es posible
            Optional<RegistroPago> optionalPago = registroPagoService.findById(id); // Necesitarás este método en tu servicio
            Long ventaId = optionalPago.map(p -> p.getVenta().getId()).orElse(null);

            if (ventaId != null) {
                redirectAttributes.addFlashAttribute("error", e.getMessage());
                return "redirect:/ventas/details/" + ventaId;
            } else {
                redirectAttributes.addFlashAttribute("error", e.getMessage());
                return "redirect:/ventas"; // último recurso
            }
        }
    }


/*
    @PostMapping("/cambiar-estado/{id}")
    public String cambiarEstadoPago(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            RegistroPago pago = registroPagoService.cambiarEstadoPago(id);
            redirectAttributes.addFlashAttribute("estadoMsg", "Estado del abono actualizado.");
            return "redirect:/ventas/details/" + pago.getVenta().getId();
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/ventas/details/" + id;
        }
    }

 */


    /*
    @PostMapping("/cambiar-estado/{id}")
    public String cambiarEstadoPago(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            registroPagoService.cambiarEstadoPago(id);
            redirectAttributes.addFlashAttribute("estadoMsg", "Estado del abono actualizado.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/ventas/details/" + id; // o pago.getVenta().getId() si lo necesitas
    }
     */






}

