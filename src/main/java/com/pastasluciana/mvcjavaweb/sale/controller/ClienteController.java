package com.pastasluciana.mvcjavaweb.sale.controller;

import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import com.pastasluciana.mvcjavaweb.sale.model.Cliente;
import com.pastasluciana.mvcjavaweb.sale.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;


@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    // Listar clientes
    @GetMapping
    @PreAuthorize("hasAuthority('ver-cliente')")
    public String listClientes(Model model) {
        model.addAttribute("clientes", clienteService.findAll());
        model.addAttribute("title", "Clientes");
        model.addAttribute("content", "Cliente/main");
        return "layouts/main_dashboard";
    }

    // Mostrar formulario para crear un cliente
    @GetMapping("/create")
    @PreAuthorize("hasAuthority('crear-cliente')")
    public String createClienteForm(Model model) {
        model.addAttribute("datosPersona", new DatosPersona());
        model.addAttribute("title", "Crear Cliente");
        model.addAttribute("content", "Cliente/create");
        return "layouts/main_dashboard";
    }

    // Guardar un nuevo cliente
    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-cliente')")
    public String storeCliente(@ModelAttribute DatosPersona datosPersona) {
        clienteService.save(datosPersona);
        return "redirect:/clientes";
    }

    // Mostrar formulario para editar un cliente
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAuthority('editar-cliente')")
    public String editClienteForm(@PathVariable Long id, Model model) {
        Optional<Cliente> optionalCliente = clienteService.findById(id);
        if (optionalCliente.isPresent()) {
            model.addAttribute("cliente", optionalCliente.get());
            model.addAttribute("title", "Editar Cliente");
            model.addAttribute("content", "Cliente/edit");
            return "layouts/main_dashboard";
        }
        return "redirect:/clientes";
    }

    // Actualizar un cliente
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('editar-cliente')")
    public String updateCliente(@PathVariable Long id, @ModelAttribute DatosPersona datosPersona) {
        clienteService.updateCliente(id, datosPersona);
        return "redirect:/clientes";
    }

    // Eliminar un cliente
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-cliente')")
    public String deleteCliente(@PathVariable Long id, Model model) {
        try {
            clienteService.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Este cliente no se puede eliminar porque tiene registros asociados.");
            model.addAttribute("clientes", clienteService.findAll());
            model.addAttribute("title", "Clientes");
            model.addAttribute("content", "Cliente/main");
            return "alerts/general_alert";
        }
        return "redirect:/clientes";
    }

    // Cambiar estado del cliente (activo/inactivo)
    @PostMapping("/toggle-status/{id}")
    @PreAuthorize("hasAuthority('estado-cliente')")
    public String toggleClienteStatus(@PathVariable Long id) {
        clienteService.cambiarEstado(id);
        return "redirect:/clientes";
    }


    @PostMapping("/api/store")
    @ResponseBody
    @PreAuthorize("hasAuthority('crear-cliente')")
    public ResponseEntity<?> crearClienteDesdeVenta(@RequestBody Map<String, String> datos) {
        try {
            DatosPersona persona = new DatosPersona();
            persona.setNumeroDocumento(datos.get("numeroDocumento"));
            persona.setTipoDocumento(datos.get("tipoDocumento"));
            persona.setRazonSocial(datos.get("razonSocial"));
            persona.setEmail(datos.get("email"));
            persona.setDireccion(datos.get("direccion"));
            persona.setNumeroCelular(datos.get("numeroCelular"));
            persona.setTipoPersona(datos.get("tipoPersona"));
            persona.setDepartamento(datos.get("departamento"));
            persona.setCiudad(datos.get("ciudad"));
            persona.setEstado(true);

            Cliente nuevoCliente = clienteService.save(persona);

            return ResponseEntity.ok(nuevoCliente); // Devuelve el objeto creado como JSON
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al crear cliente");
        }
    }

}
