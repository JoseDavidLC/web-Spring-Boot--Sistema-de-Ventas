package com.pastasluciana.mvcjavaweb.inventory.service;

import com.pastasluciana.mvcjavaweb.commons.factory.ProveedorFactory;
import com.pastasluciana.mvcjavaweb.commons.repository.DatosPersonaRepository;
import com.pastasluciana.mvcjavaweb.inventory.model.Proveedor;
import com.pastasluciana.mvcjavaweb.inventory.repository.ProveedorRepository;
import com.pastasluciana.mvcjavaweb.commons.service.DatosPersonaService;
import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import com.pastasluciana.mvcjavaweb.system.service.EmailService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProveedorService {

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private DatosPersonaService datosPersonaService;

    @Autowired
    private DatosPersonaRepository datosPersonaRepository;

    @Autowired
    private EmailService emailService;

    private final ProveedorFactory proveedorFactory = new ProveedorFactory();// Usamos la fábrica



    public List<Proveedor> findAll() {
        return proveedorRepository.findAll();
    }

    public  List<Proveedor> optenerProveedoresActivos(){
        return  proveedorRepository.findByDatosPersona_EstadoTrue();
    }

    public Optional<Proveedor> findById(Long id) {
        return proveedorRepository.findById(id);
    }



    // Guardar proveedor con correo de confirmación
    @Transactional
    public Proveedor save(DatosPersona datosPersona) {


        DatosPersona savedDatos = datosPersonaService.save(datosPersona);
        Proveedor proveedor = proveedorFactory.crearProveedor(savedDatos);
        Proveedor savedProveedor = proveedorRepository.save(proveedor);

        String emailDestino = savedDatos.getEmail();
        String asunto = "¡Registro exitoso en Pastas Luciana!";
        String mensaje = "¡Hola " + savedDatos.getRazonSocial() + "!\n\n" +
                "Gracias por unirte como proveedor a *Pastas Luciana*. Hemos registrado tu información exitosamente.\n\n" +
                "Estamos encantados de contar contigo para adquirir productos de calidad para nuestros clientes.\n\n" +
                "Si tienes alguna consulta, estamos a tu disposición.\n\n" +
                "Saludos cordiales,\n" +
                "El equipo de Pastas Luciana";

        emailService.enviarCorreo(emailDestino, asunto, mensaje);
        return savedProveedor;
    }

    // Actualizar proveedor con notificación
    @Transactional
    public Proveedor updateProveedor(Long proveedorId, DatosPersona nuevosDatos) {
        Proveedor proveedor = proveedorRepository.findById(proveedorId)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado con ID: " + proveedorId));

        DatosPersona datosActualizados = datosPersonaService.actualizarDatosPersona(
                proveedor.getDatosPersona().getId(), nuevosDatos);
        proveedor.setDatosPersona(datosActualizados);
        Proveedor actualizado = proveedorRepository.save(proveedor);

        String emailDestino = datosActualizados.getEmail();
        String asunto = "Actualización de datos en Pastas Luciana";
        String mensaje = "¡Hola " + datosActualizados.getRazonSocial() + "!\n\n" +
                "Te informamos que tu información como proveedor ha sido actualizada correctamente en nuestro sistema.\n\n" +
                "Si no solicitarte esta modificación, por favor contáctanos.\n\n" +
                "Gracias por tu compromiso con Pastas Luciana.\n\n" +
                "Atentamente,\n" +
                "El equipo de Pastas Luciana";

        emailService.enviarCorreo(emailDestino, asunto, mensaje);
        return actualizado;
    }

    // Eliminar proveedor con notificación
    public void deleteById(Long id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));

        String email = proveedor.getDatosPersona().getEmail();
        String nombre = proveedor.getDatosPersona().getRazonSocial();

        proveedorRepository.deleteById(id);

        String asunto = "Tus datos han sido eliminados de Pastas Luciana";
        String mensaje = "Hola " + nombre + ",\n\n" +
                "Te informamos que tu información ha sido eliminada correctamente de nuestro sistema.\n\n" +
                "Agradecemos el tiempo que formaste parte de nuestra red de proveedores.\n\n" +
                "Esperamos poder contar contigo nuevamente en el futuro.\n\n" +
                "Saludos,\n" +
                "El equipo de Pastas Luciana";

        emailService.enviarCorreo(email, asunto, mensaje);
    }

    // Cambiar estado del proveedor con notificación
    @Transactional
    public void cambiarEstado(Long proveedorId) {
        Proveedor proveedor = proveedorRepository.findById(proveedorId)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));

        DatosPersona datos = proveedor.getDatosPersona();
        datosPersonaService.cambiarEstado(datos.getId());

        Boolean nuevoEstado = !datos.getEstado(); // Estado después del cambio
        String mensaje;
        String asunto;

        if (!nuevoEstado) {
            asunto = "Tu información ha sido activada";
            mensaje = "¡Hola " + datos.getRazonSocial() + "!\n\n" +
                    "Te informamos que tu información ha sido reactivada en nuestro sistema.\n\n" +
                    "Gracias por seguir siendo parte de *Pastas Luciana*.\n\n" +
                    "Con aprecio,\n" +
                    "El equipo de Pastas Luciana";
        } else {
            asunto = "Tu información ha sido desactivada";
            mensaje = "Hola " + datos.getRazonSocial() + ",\n\n" +
                    "Te informamos que tu información ha sido desactivada en el sistema de *Pastas Luciana*.\n\n" +
                    "Si necesitas reactivarla, no dudes en escribirnos.\n\n" +
                    "Gracias por tu colaboración.\n\n" +
                    "El equipo de Pastas Luciana";
        }

        emailService.enviarCorreo(datos.getEmail(), asunto, mensaje);
    }
        /*
    public Proveedor save(Proveedor proveedor) {
        DatosPersona datosPersona = datosPersonaService.save(proveedor.getDatosPersona());
        proveedor.setDatosPersona(datosPersona);
        return proveedorRepository.save(proveedor);
    }
     */

    /*
    @Transactional
    public void cambiarEstado(Long proveedorId) {
        Proveedor proveedor = proveedorRepository.findById(proveedorId)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));

        DatosPersona datos = proveedor.getDatosPersona();
        datos.setEstado(!datos.getEstado()); // Invierte el estado
        datosPersonaRepository.save(datos);
    }
     */
}
