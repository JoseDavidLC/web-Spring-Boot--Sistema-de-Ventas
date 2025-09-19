package com.pastasluciana.mvcjavaweb.sale.controller;

import com.pastasluciana.mvcjavaweb.sale.enums.EstadoAtencion;
import com.pastasluciana.mvcjavaweb.sale.repository.LeadRequestRepository;
import com.pastasluciana.mvcjavaweb.sale.service.LeadRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/leads")
public class LeadRequestController {

    @Autowired
    private LeadRequestService leadRequestService;

    @Autowired
    private LeadRequestRepository leadRequestRepository;

    @GetMapping
    @PreAuthorize("hasAuthority('gestionar-cliente')")
    public String listarTodosLosLeads(Model model) {
        model.addAttribute("leads", leadRequestService.obtenerTodos());
        model.addAttribute("title", "Futuros clientes");
        model.addAttribute("content", "Leads/main");
        return "layouts/main_dashboard";
    }

    @GetMapping("/pendientes")
    @PreAuthorize("hasAuthority('gestionar-cliente')")
    public String listarLeadsPendientes(Model model) {
        model.addAttribute("leads", leadRequestRepository.findByEstadoAtencion(EstadoAtencion.PENDIENTE));
        model.addAttribute("title", "Clientes pendientes");
        model.addAttribute("content", "Leads/main");
        return "layouts/main_dashboard";
    }

    @PostMapping("/registrar")
    public String registrarLeadDesdeIndex(
            @RequestParam String nombre,
            @RequestParam String email,
            @RequestParam(name = "n_celular") String celular,
            @RequestParam String mensaje,
            RedirectAttributes redirectAttrs
    ) {
        try {
            leadRequestService.registrarLead(nombre, email, celular, mensaje);
            redirectAttrs.addFlashAttribute("leadSuccess", true);
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("leadError", true);
        }

        return "redirect:/#contact";
    }

    @PostMapping("/gestionar/{id}")
    @PreAuthorize("hasAuthority('gestionar-cliente')")
    public String gestionarLead(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            leadRequestService.gestionarLead(id);
            redirectAttrs.addFlashAttribute("gestionSuccess", true);
        } catch (IllegalStateException e) {
            redirectAttrs.addFlashAttribute("gestionWarning", e.getMessage());
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("gestionError", "Error inesperado al gestionar el lead.");
        }
        return "redirect:/leads";
    }

}
