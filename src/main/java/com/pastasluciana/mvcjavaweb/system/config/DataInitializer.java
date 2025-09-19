package com.pastasluciana.mvcjavaweb.system.config;

import com.pastasluciana.mvcjavaweb.system.Repository.CuentaRepository;
import com.pastasluciana.mvcjavaweb.system.Repository.EmpleadoRepository;
import com.pastasluciana.mvcjavaweb.system.Repository.PermisoRepository;
import com.pastasluciana.mvcjavaweb.system.Repository.RoleRepository;
import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import com.pastasluciana.mvcjavaweb.system.model.Permiso;
import com.pastasluciana.mvcjavaweb.system.model.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;


import org.springframework.stereotype.Component;

import jakarta.transaction.Transactional;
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

    @Autowired
    private PasswordEncoder passwordEncoder; // Inyectar PasswordEncoder

    @Override
    @Transactional
    public void run(String... args) {
        /*
        // Lista de permisos
        List<String> permisosNombres = Arrays.asList(
                "ver-categoria", "crear-categoria", "editar-categoria", "eliminar-categoria",
                "ver-cliente", "crear-cliente", "editar-cliente", "eliminar-cliente",
                "ver-suministro", "crear-suministro", "mostrar-suministro", "eliminar-suministro",
                "ver-marca", "crear-marca", "editar-marca", "eliminar-marca",
                "ver-presentacione", "crear-presentacione", "editar-presentacione", "eliminar-presentacione",
                "ver-producto", "crear-producto", "editar-producto", "eliminar-producto",
                "ver-proveedore", "crear-proveedore", "editar-proveedore", "eliminar-proveedore",
                "ver-venta", "crear-venta", "mostrar-venta", "eliminar-venta",
                "ver-role", "crear-role", "editar-role", "eliminar-role",
                "ver-user", "crear-user", "editar-user", "eliminar-user",
                "ver-perfil", "editar-perfil"
        );
         */
        // Lista de permisos
        List<String> permisosNombres = Arrays.asList(

                //Permisos de Reporte
                "ver-reporte-venta",
                "ver-reporte-inventario",

                // Permisos de Categoría
                "ver-categoria",
                "crear-categoria",
                "editar-categoria",
                "eliminar-categoria",
                "estado-categoria",

                // Permisos de Marca
                "ver-marca",
                "crear-marca",
                "editar-marca",
                "eliminar-marca",
                "estado-marca",

                // Permisos de Presentación
                "ver-presentacione",
                "crear-presentacione",
                "editar-presentacione",
                "eliminar-presentacione",
                "estado-presentacion",

                // Permisos de Producto
                "ver-producto",
                "ver-detalles-producto",
                "crear-producto",
                "editar-producto",
                "eliminar-producto",
                "estado-producto",

                // Permisos de Lote
                "ver-lote",
                "crear-lote",
                "editar-lote",
                "eliminar-lote",
                "estado-lote",

                // Permisos de Proveedor
                "ver-proveedore",
                "crear-proveedore",
                "editar-proveedore",
                "eliminar-proveedore",
                "estado-proveedore",

                // Permisos de Suministro
                "ver-suministro",
                "crear-suministro",
                "mostrar-suministro",
                "eliminar-suministro",
                "estado-suministro",
                "gestinar-suministro",

                //Permisos de Insumo
                "ver-insumo",
                "crear-insumo",
                "mostrar-insumo",
                //"eliminar-insumo",
                "estado-insumo",

                // Permisos de Cliente
                "ver-cliente",
                "crear-cliente",
                "editar-cliente",
                "eliminar-cliente",
                "estado-cliente",
                "gestionar-cliente",

                // Permisos de Venta
                "ver-venta",
                "crear-venta",
                "mostrar-venta",
                "estado-venta",
                "gestionar-venta",
                "Recordar-pago-venta",
                "gestionar-pago-venta",


                // Permisos de Role
                "ver-role",
                "crear-role",
                "editar-role",
                "eliminar-role",
                "dellates-role",

                // Permisos de Usuario (Empleado)
                "ver-user",
                "crear-user",
                "editar-user",
                "eliminar-user",
                "estado-user",

                // Permisos de Perfil
                "ver-perfil",
                "editar-perfil"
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

        // Verificar si ya existe una cuenta con el nombre de usuario "Lucia"
        Optional<Cuenta> cuentaExistente = cuentaRepository.findByNombreUser("Lucia");

        if (cuentaExistente.isEmpty()) {
            // Crear una nueva cuenta solo si no existe
            Cuenta cuenta = new Cuenta();
            cuenta.setNombreUser("Lucia"); // aca devo de poner lucia  ya no es admin
            cuenta.setEmail("pastasluciana2025@gmail.com");

            // Encriptar la contraseña antes de guardarla
            String contraseñaEncriptada = passwordEncoder.encode("admin123");
            cuenta.setContraseña(contraseñaEncriptada);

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
