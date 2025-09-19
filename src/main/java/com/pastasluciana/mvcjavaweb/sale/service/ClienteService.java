package com.pastasluciana.mvcjavaweb.sale.service;

import com.pastasluciana.mvcjavaweb.commons.factory.ClienteFactory;
import com.pastasluciana.mvcjavaweb.commons.repository.DatosPersonaRepository;
import com.pastasluciana.mvcjavaweb.inventory.model.Proveedor;
import com.pastasluciana.mvcjavaweb.sale.model.Cliente;
import com.pastasluciana.mvcjavaweb.sale.repository.ClienteRepository;
import com.pastasluciana.mvcjavaweb.commons.service.DatosPersonaService;
import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import com.pastasluciana.mvcjavaweb.system.service.EmailService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private DatosPersonaService datosPersonaService;

    @Autowired
    private DatosPersonaRepository datosPersonaRepository;

    @Autowired
    private EmailService emailService;

    private final ClienteFactory clienteFactory = new ClienteFactory(); // Usamos la fábrica

    public List<Cliente> findAll() {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> findById(Long id) {
        return clienteRepository.findById(id);
    }

    public  List<Cliente> optenerClientesActivos(){
        return  clienteRepository.findByDatosPersona_EstadoTrue();
    }


    //Guardar Cliente
    @Transactional
    public Cliente save(DatosPersona datosPersona) {
        DatosPersona savedDatos = datosPersonaService.save(datosPersona);
        // Creamos el cliente usando Abstract Factory
        Cliente cliente = clienteFactory.crearCliente(savedDatos);
        Cliente savedCliente = clienteRepository.save(cliente);

        String emailDestino = savedDatos.getEmail();
        String asunto = "¡Bienvenido a Pastas Luciana!";
        String mensaje = "¡Hola " + savedDatos.getRazonSocial() + "!\n\n" +
                "Gracias te informamos que hemos recibido tu información correctamente y estamos encantados de darte la bienvenida a nuestra familia de amantes de la buena pasta.\n\n" +
                "Si tienes alguna pregunta o necesitas más información o actualizar tus datos, no dudes en contactarnos. ¡Será un placer atenderte!\n\n" +
                "Con cariño,\n" +
                "El equipo de Pastas Luciana";

        emailService.enviarCorreo(emailDestino, asunto, mensaje);

        return savedCliente;
    }


    //Actualizar Cliente
    @Transactional
    public Cliente updateCliente(Long clienteId, DatosPersona nuevosDatos) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + clienteId));

        DatosPersona datosActualizados = datosPersonaService.actualizarDatosPersona(cliente.getDatosPersona().getId(), nuevosDatos);
        cliente.setDatosPersona(datosActualizados);
        Cliente actualizado = clienteRepository.save(cliente);

        String emailDestino = datosActualizados.getEmail();
        String asunto = "Tus datos han sido actualizados en Pastas Luciana";
        String mensaje = "¡Hola " + datosActualizados.getRazonSocial() + "!\n\n" +
                "Queremos informarte que tus datos han sido actualizados correctamente en nuestro sistema. En Pastas Luciana, tu información es muy importante para nosotros y la mantenemos siempre segura y actualizada.\n\n" +
                "Si no solicitaste esta modificación o tienes alguna duda, por favor contáctanos de inmediato. Estamos aquí para ayudarte.\n\n" +
                "¡Gracias por seguir confiando en nosotros!\n\n" +
                "Con aprecio,\n" +
                "El equipo de Pastas Luciana";

        emailService.enviarCorreo(emailDestino, asunto, mensaje);

        return actualizado;
    }



    public void deleteById(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        String emailDestino = cliente.getDatosPersona().getEmail();
        String nombre = cliente.getDatosPersona().getRazonSocial();

        clienteRepository.deleteById(id);

        String asunto = "Tus datos ha sido eliminados de Pastas Luciana";
        String mensaje = "¡Hola " + nombre + "!\n\n" +
                "Te confirmamos que tus datos ha sido eliminados correctamente de nuestro sistema.\n\n" +
                "Lamentamos verte partir, pero agradecemos sinceramente el tiempo que fuiste parte de la familia *Pastas Luciana*.\n\n" +
                "Si en el futuro decides volver, estaremos encantados de recibirte nuevamente.\n\n" +
                "Con gratitud,\n" +
                "El equipo de Pastas Luciana";

        emailService.enviarCorreo(emailDestino, asunto, mensaje);
    }


    @Transactional
    public void cambiarEstado(Long clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        DatosPersona datos = cliente.getDatosPersona();
        datosPersonaService.cambiarEstado(datos.getId());

        Boolean nuevoEstado = !datos.getEstado(); // Estado después del cambio
        String mensaje;
        String asunto;

        if (!nuevoEstado) {
            // Activación de información
            asunto = "¡Tu información ha sido activada!";
            mensaje = "¡Hola " + datos.getRazonSocial() + "!\n\n" +
                    "Te informamos que tu información ha sido activada nuevamente en nuestro sistema. Ya formas parte activa de la base de datos de *Pastas Luciana*.\n\n" +
                    "Si necesitas actualizar algún dato o tienes consultas, estamos aquí para ayudarte.\n\n" +
                    "Con aprecio,\n" +
                    "El equipo de Pastas Luciana";
        } else {
            // Desactivación de información
            asunto = "Tu información ha sido desactivada";
            mensaje = "Hola " + datos.getRazonSocial() + ",\n\n" +
                    "Queremos informarte que tu información ha sido desactivada en el sistema de *Pastas Luciana*.\n\n" +
                    "Si esto fue un error o deseas volver a estar activo en nuestra base de datos, por favor contáctanos. Estaremos encantados de asistirte.\n\n" +
                    "Gracias por tu tiempo y confianza.\n\n" +
                    "Con gratitud,\n" +
                    "El equipo de Pastas Luciana";
        }

        emailService.enviarCorreo(datos.getEmail(), asunto, mensaje);
    }





    /*
    @Transactional
    public void cambiarEstado(Long clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        DatosPersona datos = cliente.getDatosPersona();
        datos.setEstado(!datos.getEstado()); // Invierte el estado (true -> false, false -> true)
        datosPersonaRepository.save(datos);
    }

     */

    /*

        @Transactional
    public Cliente updateCliente(Long clienteId, DatosPersona nuevosDatos) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + clienteId));

        DatosPersona datosActualizados = actualizarDatosPersona(cliente.getDatosPersona().getId(), nuevosDatos);
        cliente.setDatosPersona(datosActualizados);

        return clienteRepository.save(cliente);
    }
    // Método privado para actualizar DatosPersona sin duplicar código
    private DatosPersona actualizarDatosPersona(Long datosPersonaId, DatosPersona nuevosDatos) {
        DatosPersona datosExistente = datosPersonaRepository.findById(datosPersonaId)
                .orElseThrow(() -> new RuntimeException("DatosPersonales no encontrados con ID: " + datosPersonaId));

        datosExistente.setRazonSocial(nuevosDatos.getRazonSocial());
        datosExistente.setDireccion(nuevosDatos.getDireccion());
        datosExistente.setNumeroCelular(nuevosDatos.getNumeroCelular());
        datosExistente.setTipoPersona(nuevosDatos.getTipoPersona());
        datosExistente.setNumeroDocumento(nuevosDatos.getNumeroDocumento());
        datosExistente.setTipoDocumento(nuevosDatos.getTipoDocumento());
        datosExistente.setDepartamento(nuevosDatos.getDepartamento());
        datosExistente.setCiudad(nuevosDatos.getCiudad());

        return datosPersonaRepository.save(datosExistente);
    }

     */

}
