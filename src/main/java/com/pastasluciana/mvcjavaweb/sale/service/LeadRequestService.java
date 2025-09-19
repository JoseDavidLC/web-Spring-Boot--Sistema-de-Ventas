package com.pastasluciana.mvcjavaweb.sale.service;


import com.pastasluciana.mvcjavaweb.sale.enums.EstadoAtencion;
import com.pastasluciana.mvcjavaweb.sale.model.LeadRequest;
import com.pastasluciana.mvcjavaweb.sale.repository.LeadRequestRepository;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import com.pastasluciana.mvcjavaweb.system.service.EmailService;
import com.pastasluciana.mvcjavaweb.system.service.UserSessionService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeadRequestService {

    @Autowired
    private LeadRequestRepository leadRequestRepository;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private EmailService emailService;

    public List<LeadRequest> obtenerTodos(){
        return leadRequestRepository.findAll();
    }


    /**
     * Método para registrar un nuevo lead cuando un cliente solicita información
     */
    @Transactional
    public LeadRequest registrarLead(String nombre, String email, String celular, String mensaje) {
        LeadRequest lead = new LeadRequest();
        lead.setNombre(nombre);
        lead.setEmail(email);
        lead.setNumeroCelular(celular);
        lead.setMensaje(mensaje);
        lead.setEstadoAtencion(EstadoAtencion.PENDIENTE);

        LeadRequest guardado = leadRequestRepository.save(lead);

        // Enviar correo al cliente
        String asunto = "Hemos recibido tu solicitud – Pastas Luciana";
        String cuerpo = "Hola " + nombre + ",\n\n"
                + "¡Gracias por tu interés en *Pastas Luciana*! Hemos recibido tu solicitud y muy pronto uno de nuestros asesores se pondrá en contacto contigo para brindarte toda la información que necesitas.\n\n"
                + "En Pastas Luciana nos apasiona llevar a tu mesa el auténtico sabor de la pasta artesanal. Será un placer acompañarte en este camino.\n\n"
                + "Con cariño,\n"
                + "El equipo de Pastas Luciana 🍝";

        emailService.enviarCorreo(email, asunto, cuerpo);

        return guardado;
    }


    /**
     * Método para gestionar (atender) una solicitud: cambia el estado a ATENDIDO y asigna el empleado
     */
    @Transactional
    public void gestionarLead(Long id) {
        LeadRequest lead = leadRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lead no encontrado con ID: " + id));

        if (lead.getEstadoAtencion() == EstadoAtencion.ATENDIDO) {
            throw new IllegalStateException("Este lead ya ha sido atendido.");
        }

        Empleado empleado = userSessionService.obtenerEmpleadoActual();
        lead.setEmpleado(empleado);
        lead.setEstadoAtencion(EstadoAtencion.ATENDIDO);

        leadRequestRepository.save(lead);

        // Enviar correo al cliente indicando que fue atendido
        String asunto = "Tu solicitud ha sido atendida - Pastas Luciana";
        String cuerpo = "Hola " + lead.getNombre() + ",\n\n"
                + "¡Gracias por ponerte en contacto con *Pastas Luciana*! Uno de nuestros asesores ha revisado tu solicitud y esperamos que la información proporcionada sea de tu agrado.\n\n"
                + "Nos apasiona compartir el sabor y la tradición de nuestras pastas artesanales, y nos encantaría que formes parte de la familia Luciana. Si tienes más preguntas o estás listo para dar el siguiente paso, estaremos encantados de acompañarte.\n\n"
                + "Gracias por confiar en nosotros.\n"
                + "Con cariño,\n"
                + "El equipo de atención de Pastas Luciana 🍝";

        emailService.enviarCorreo(lead.getEmail(), asunto, cuerpo);
    }
}