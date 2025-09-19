package com.pastasluciana.mvcjavaweb.system.config;

import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import com.pastasluciana.mvcjavaweb.inventory.model.Proveedor;
import com.pastasluciana.mvcjavaweb.system.Repository.CuentaRepository;
import com.pastasluciana.mvcjavaweb.system.Repository.EmpleadoRepository;
import com.pastasluciana.mvcjavaweb.system.Repository.PermisoRepository;
import com.pastasluciana.mvcjavaweb.system.Repository.RoleRepository;
import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import com.pastasluciana.mvcjavaweb.system.model.Permiso;
import com.pastasluciana.mvcjavaweb.system.model.Role;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.*;

public class Prueba {
    /*

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorizeRequests ->
                        authorizeRequests
                                .requestMatchers("/css/**", "/js/**", "/img/**").permitAll() // Permitir el acceso a los archivos estáticos
                                .requestMatchers("/login", "/").permitAll() // Permitir login y página de inicio sin autenticación
                                .anyRequest().authenticated() // Requiere autenticación para todas las demás páginas
                )
                .formLogin(formLogin ->
                        formLogin
                                .loginPage("/login") // Página personalizada de login
                                .loginProcessingUrl("/login") // Procesar formulario de login en esta URL
                                .defaultSuccessUrl("/dashboard", true) // Redirigir a dashboard si el login es exitoso
                                .failureUrl("/login?error=true") // Redirigir a login con error
                                .permitAll()
                )
                .logout(logout ->
                        logout
                                .logoutUrl("/logout") // URL para logout
                                .logoutSuccessUrl("/login?logout=true") // Redirigir a login después de logout
                                .permitAll()
                )
                .userDetailsService(userDetailsService()); // Usar el servicio de autenticación

        return http.build(); // Cambios en Spring Security 6.x requieren esta llamada para construir el objeto http
    }















package com.pastasluciana.mvcjavaweb.system.config;

import com.pastasluciana.mvcjavaweb.system.Repository.CuentaRepository;
import com.pastasluciana.mvcjavaweb.system.Repository.EmpleadoRepository;
import com.pastasluciana.mvcjavaweb.system.Repository.PermisoRepository;
import com.pastasluciana.mvcjavaweb.system.Repository.RoleRepository;
import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import com.pastasluciana.mvcjavaweb.system.model.Permiso;
import com.pastasluciana.mvcjavaweb.system.model.Role;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private PermisoRepository permisoRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Override
    @Transactional
    public void run(String... args) {
        // Lista de permisos
        List<String> permisosNombres = Arrays.asList(
                "ver-categoria", "crear-categoria", "editar-categoria", "eliminar-categoria",
                "ver-cliente", "crear-cliente", "editar-cliente", "eliminar-cliente",
                "ver-compra", "crear-compra", "mostrar-compra", "eliminar-compra",
                "ver-marca", "crear-marca", "editar-marca", "eliminar-marca",
                "ver-presentacione", "crear-presentacione", "editar-presentacione", "eliminar-presentacione",
                "ver-producto", "crear-producto", "editar-producto", "eliminar-producto",
                "ver-proveedore", "crear-proveedore", "editar-proveedore", "eliminar-proveedore",
                "ver-venta", "crear-venta", "mostrar-venta", "eliminar-venta",
                "ver-role", "crear-role", "editar-role", "eliminar-role",
                "ver-user", "crear-user", "editar-user", "eliminar-user",
                "ver-perfil", "editar-perfil"
        );

        // Guardar permisos si no existen
        List<Permiso> permisos = new ArrayList<>();
        for (String permisoNombre : permisosNombres) {
            if (!permisoRepository.existsByNombre(permisoNombre)) {
                permisos.add(permisoRepository.save(new Permiso(permisoNombre)));
            } else {
                permisos.add(permisoRepository.findByNombre(permisoNombre).get());
            }
        }

        // Crear el rol Administrador y asignarle todos los permisos
        Role adminRole;
        if (!roleRepository.existsByNombre("Administrador")) {
            adminRole = new Role("Administrador");
            adminRole.setPermisos(new HashSet<>(permisos));
            roleRepository.save(adminRole);
        } else {
            adminRole = roleRepository.findByNombre("Administrador").get();
            adminRole.getPermisos().addAll(permisos);
            roleRepository.save(adminRole);
        }

        // Verificar si ya existe una cuenta con el nombre de usuario "admin"
        Optional<Cuenta> cuentaExistente = cuentaRepository.findByNombreUser("admin");

        if (cuentaExistente.isEmpty()) {
            // Crear una nueva cuenta solo si no existe
            Cuenta cuenta = new Cuenta();
            cuenta.setNombreUser("Lucia");
            cuenta.setEmail("hdsena07@gmail.com");
            cuenta.setContraseña("admin123");
            cuenta.setEstado(1);  // Suponiendo que 1 significa activo
            cuenta.setImagenPath(""); // Puedes dejarla vacía por ahora

            // Asignar el rol de administrador
            cuenta.setRol(adminRole);

            // Guardar la cuenta en la base de datos
            cuentaRepository.save(cuenta);

            // Crear un empleado asociado con esta cuenta
            Empleado empleado = new Empleado();
            empleado.setCuenta(cuenta);

            // Guardar el empleado en la base de datos
            empleadoRepository.save(empleado);
        } else {
            // Si la cuenta ya existe, simplemente verificamos si el empleado ya está asociado.
            Empleado empleadoExistente = empleadoRepository.findByCuenta(cuentaExistente.get()).orElse(null);

            if (empleadoExistente == null) {
                // Si no existe un empleado asociado, lo creamos
                Empleado nuevoEmpleado = new Empleado();
                nuevoEmpleado.setCuenta(cuentaExistente.get());

                // Guardar el empleado en la base de datos
                empleadoRepository.save(nuevoEmpleado);
            }
        }
    }
}


*/
    /*

    package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import com.pastasluciana.mvcjavaweb.inventory.model.Proveedor;
import com.pastasluciana.mvcjavaweb.inventory.service.ProveedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/proveedores")
public class ProveedorController {

    @Autowired
    private ProveedorService proveedorService;

    // Listar proveedores
    @GetMapping
    public String listProveedores(Model model) {
        model.addAttribute("proveedores", proveedorService.findAll());
        model.addAttribute("title", "Proveedores");
        model.addAttribute("content", "Proveedor/index");
        return "layouts/main_dashboard";
    }

    // Mostrar formulario para crear un proveedor
    @GetMapping("/create")
    public String createProveedorForm(Model model) {
        model.addAttribute("datosPersona", new DatosPersona());
        model.addAttribute("title", "Crear Proveedor");
        model.addAttribute("content", "Proveedor/create");
        return "layouts/main_dashboard";
    }

    // Guardar un nuevo proveedor
    @PostMapping("/store")
    public String storeProveedor(@ModelAttribute DatosPersona datosPersona) {
        proveedorService.save(datosPersona);
        return "redirect:/proveedores";
    }

    // Mostrar formulario para editar un proveedor
    @GetMapping("/edit/{id}")
    public String editProveedorForm(@PathVariable Long id, Model model) {
        Optional<Proveedor> optionalProveedor = proveedorService.findById(id);
        if (optionalProveedor.isPresent()) {
            model.addAttribute("proveedor", optionalProveedor.get());
            model.addAttribute("title", "Editar Proveedor");
            model.addAttribute("content", "Proveedor/edit");
            return "layouts/main_dashboard";
        }
        return "redirect:/proveedores";
    }

    // Actualizar un proveedor
    /*
    @PostMapping("/update/{id}")
    public String updateProveedor(@PathVariable Long id, @ModelAttribute DatosPersona datosPersona) {
        proveedorService.save(datosPersona);
        return "redirect:/proveedores";
    }
     */
    /*
    // Actualizar un proveedor
    @PostMapping("/update/{id}")
    public String updateProveedor(@PathVariable Long id, @ModelAttribute DatosPersona datosPersona) {
        Optional<Proveedor> optionalProveedor = proveedorService.findById(id);
        if (optionalProveedor.isPresent()) {
            Proveedor proveedor = optionalProveedor.get();
            proveedor.setDatosPersona(datosPersona);  // Actualizar datosPersona en el proveedor
            proveedorService.save(proveedor.getDatosPersona());
        }
        return "redirect:/proveedores";
    }

    // Eliminar un proveedor
    @PostMapping("/delete/{id}")
    public String deleteProveedor(@PathVariable Long id, Model model) {
        try {
            proveedorService.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Este proveedor no se puede eliminar porque tiene registros asociados.");
            model.addAttribute("proveedores", proveedorService.findAll());
            model.addAttribute("title", "Proveedores");
            model.addAttribute("content", "Proveedor/index");
            return "alerts/general_alert";
        }
        return "redirect:/proveedores";
    }

    // Cambiar estado del proveedor (activo/inactivo)
    @PostMapping("/toggle-status/{id}")
    public String toggleProveedorStatus(@PathVariable Long id) {
        proveedorService.cambiarEstado(id);
        return "redirect:/proveedores";
    }
}





    */


}
