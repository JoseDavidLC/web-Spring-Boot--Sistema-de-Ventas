package com.pastasluciana.mvcjavaweb.system.config;


import com.pastasluciana.mvcjavaweb.system.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.thymeleaf.extras.springsecurity6.dialect.SpringSecurityDialect;

import java.util.List;
//import org.thymeleaf.extras.springsecurity6.dialect.SpringSecurityDialect;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


    @Bean
    public SpringSecurityDialect springSecurityDialect() {
        return new SpringSecurityDialect(); // Permite usar etiquetas de seguridad en Thymeleaf (sec:authorize).
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Usar BCrypt para encriptar las contraseñas
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return new CustomUserDetailsService(); // Configurar el servicio de carga de usuario Indica que usarás tu propio UserDetailsService.
    }


    // Este método configura todas las reglas de acceso
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorizeRequests ->
                        authorizeRequests
                                .requestMatchers("/css/**", "/js/**", "/img/**","/assets/demo/**","/imagenes/productos/**","/imagenes/empleados/**").permitAll() // Permitir el acceso a los archivos estáticos
                                .requestMatchers("/login", "/","/recuperar", "/recuperar-contrasena").permitAll() // Permitir login y página de inicio sin autenticación
                                .requestMatchers("/consultas-insumo/consultar","/consultas-insumo/consultar-suministro").permitAll()
                                .requestMatchers("/consultas-venta/consultar","/consultas-venta/consultar-compra","/confirmar-recepcion/**").permitAll()
                                .requestMatchers("/leads/registrar").permitAll()

                                // Aplicamos permisos basados en la base de datos
                                .requestMatchers("/categorias").hasAuthority("ver-categoria")
                                .requestMatchers("/categorias/create").hasAuthority("crear-categoria")
                                .requestMatchers("/categorias/store").hasAuthority("crear-categoria")
                                .requestMatchers("/categorias/edit/{id}").hasAuthority("editar-categoria")
                                .requestMatchers("/categorias/update/{id}").hasAuthority("editar-categoria")
                                .requestMatchers("/categorias/delete/{id}").hasAuthority("eliminar-categoria")
                                .requestMatchers("/categorias/toggle-status/{id}").hasAuthority("estado-categoria")
                                .requestMatchers("/categorias/api/store").hasAuthority("crear-categoria")


                                .requestMatchers("/marcas").hasAuthority("ver-marca")
                                .requestMatchers("/marcas/create").hasAuthority("crear-marca")
                                .requestMatchers("/marcas/store").hasAuthority("crear-marca")
                                .requestMatchers("/marcas/edit/{id}").hasAuthority("editar-marca")
                                .requestMatchers("/marcas/update/{id}").hasAuthority("editar-marca")
                                .requestMatchers("/marcas/delete/{id}").hasAuthority("eliminar-marca")
                                .requestMatchers("/marcas/toggle-status/{id}").hasAuthority("estado-marca")
                                .requestMatchers("/marcas/api/store").hasAuthority("crear-marca")

                                .requestMatchers("/presentaciones").hasAuthority("ver-presentacione")
                                .requestMatchers("/presentaciones/create").hasAuthority("crear-presentacione")
                                .requestMatchers("/presentaciones/store").hasAuthority("crear-presentacione")
                                .requestMatchers("/presentaciones/edit/{id}").hasAuthority("editar-presentacione")
                                .requestMatchers("/presentaciones/update/{id}").hasAuthority("editar-presentacione")
                                .requestMatchers("/presentaciones/delete/{id}").hasAuthority("eliminar-presentacione")
                                .requestMatchers("/presentaciones/toggle-status/{id}").hasAuthority("estado-presentacion")
                                .requestMatchers("/presentaciones/api/store").hasAuthority("crear-presentacione")

                                .requestMatchers("/productos").hasAuthority("ver-producto")
                                .requestMatchers("/productos/info-producto/{id}").hasAuthority("ver-detalles-producto")
                                .requestMatchers("/productos/create").hasAuthority("crear-producto")
                                .requestMatchers("/productos/store").hasAuthority("crear-producto")
                                .requestMatchers("/productos/edit/{id}").hasAuthority("editar-producto")
                                .requestMatchers("/productos/update/{id}").hasAuthority("editar-producto")
                                .requestMatchers("/productos/delete/{id}").hasAuthority("eliminar-producto")
                                .requestMatchers("/productos/toggle-status/{id}").hasAuthority("estado-producto")

                                // Permisos para el controlador Lote
                                .requestMatchers("/lotes").hasAuthority("ver-lote")
                                .requestMatchers("/lotes/create").hasAuthority("crear-lote")
                                .requestMatchers("/lotes/store").hasAuthority("crear-lote")
                                .requestMatchers("/lotes/edit/{id}").hasAuthority("editar-lote")
                                .requestMatchers("/lotes/update/{id}").hasAuthority("editar-lote")
                                .requestMatchers("/lotes/delete/{id}").hasAuthority("eliminar-lote")
                                .requestMatchers("/lotes/toggle-status/{id}").hasAuthority("estado-lote")
                                .requestMatchers("/crear-lote").hasAuthority("crear-lote")

                                // Rutas para los permisos de suministro
                                .requestMatchers("/suministros").hasAuthority("ver-suministro") // Ver lista de suministros
                                .requestMatchers("/suministros/details/{id}").hasAuthority("mostrar-suministro") // Ver detalles del suministro
                                .requestMatchers("/suministros/create").hasAuthority("crear-suministro") // Crear suministro
                                .requestMatchers("/suministros/store").hasAuthority("crear-suministro") // Guardar suministro (API o formulario)
                                .requestMatchers("/suministros/solicitar/{id}").hasAuthority("gestionar-suministro") // Solicitar suministro
                                .requestMatchers("/suministros/procesar/{id}").hasAuthority("gestionar-suministro") // Procesar suministro
                                .requestMatchers("/suministros/cambiar-estado/{id}").hasAuthority("estado-suministro") // Cambiar estado del suministro
                                .requestMatchers("/suministros/delete/{id}").hasAuthority("eliminar-suministro") // Eliminar suministro

                                .requestMatchers("/insumos").hasAuthority("ver-insumo")
                                .requestMatchers("/insumos/create").hasAuthority("crear-insumo")
                                .requestMatchers("/insumos/store").hasAuthority("crear-insumo")
                                .requestMatchers("/insumos/details/{id}").hasAuthority("mostrar-insumo")
                                .requestMatchers("/insumos/cambiarEstado/{id}").hasAuthority("estado-insumo")


                                .requestMatchers("/proveedores").hasAuthority("ver-proveedore") // Ver proveedores
                                .requestMatchers("/proveedores/create").hasAuthority("crear-proveedore") // Crear proveedor
                                .requestMatchers("/proveedores/store").hasAuthority("crear-proveedore") // Guardar proveedor (API o formulario)
                                .requestMatchers("/proveedores/edit/{id}").hasAuthority("editar-proveedore") // Editar proveedor
                                .requestMatchers("/proveedores/update/{id}").hasAuthority("editar-proveedore") // Actualizar proveedor
                                .requestMatchers("/proveedores/delete/{id}").hasAuthority("eliminar-proveedore") // Eliminar proveedor
                                .requestMatchers("/proveedores/toggle-status/{id}").hasAuthority("estado-proveedore") // Cambiar estado proveedor
                                .requestMatchers("/proveedores/api/store").hasAuthority("crear-proveedore")

                                .requestMatchers("/clientes").hasAuthority("ver-cliente")
                                .requestMatchers("/clientes/create").hasAuthority("crear-cliente")
                                .requestMatchers("/clientes/store").hasAuthority("crear-cliente")
                                .requestMatchers("/clientes/edit/{id}").hasAuthority("editar-cliente")
                                .requestMatchers("/clientes/update/{id}").hasAuthority("editar-cliente")
                                .requestMatchers("/clientes/delete/{id}").hasAuthority("eliminar-cliente")
                                .requestMatchers("/clientes/toggle-status/{id}").hasAuthority("estado-cliente")
                                .requestMatchers("/clientes/api/store").hasAuthority("crear-cliente")

                                .requestMatchers("/leads").hasAuthority("gestionar-cliente")
                                .requestMatchers("/leads/pendientes").hasAuthority("gestionar-cliente")
                                .requestMatchers("/leads/gestionar/{id}").hasAuthority("gestionar-cliente")


                                // Ruta de Ventas
                                .requestMatchers("/ventas").hasAuthority("ver-venta")
                                .requestMatchers("/ventas/details/{id}").hasAuthority("mostrar-venta")
                                .requestMatchers("/ventas/create").hasAuthority("crear-venta")
                                .requestMatchers("/ventas/procesar/{id}").hasAuthority("gestionar-venta")
                                .requestMatchers("/ventas/enviar/{id}").hasAuthority("gestionar-venta")
                                .requestMatchers("/ventas/cambiar-estado/{id}").hasAuthority("estado-venta")
                                .requestMatchers("/ventas/enviarRecordatoriosPagos").hasAuthority("Recordar-pago-venta")
                                .requestMatchers("/ventas/recordarPago/{id}").hasAuthority("Recordar-pago-venta")

                                // Ruta de Registro de Pago
                                .requestMatchers("/registro-pago/crear").hasAuthority("gestionar-pago-venta")
                                .requestMatchers("/registro-pago/cambiar-estado/{id}").hasAuthority("gestionar-pago-venta")


                                .requestMatchers("/roles").hasAuthority("ver-role")
                                .requestMatchers("/roles/create").hasAuthority("crear-role")
                                .requestMatchers("/roles/store").hasAuthority("crear-role")
                                .requestMatchers("/roles/edit/{id}").hasAuthority("editar-role")
                                .requestMatchers("/roles/update/{id}").hasAuthority("editar-role")
                                .requestMatchers("/roles/delete/{id}").hasAuthority("eliminar-role")
                                .requestMatchers("/roles/info-rol/{id}").hasAuthority("dellates-role")

                                .requestMatchers("/empleados").hasAuthority("ver-user")
                                .requestMatchers("/empleados/create").hasAuthority("crear-user")
                                .requestMatchers("/empleados/store").hasAuthority("crear-user")
                                .requestMatchers("/empleados/edit/{id}").hasAuthority("editar-user")
                                .requestMatchers("/empleados/update/{id}").hasAuthority("editar-user")
                                .requestMatchers("/empleados/estado/{id}").hasAuthority("estado-user")
                                .requestMatchers("/empleados/delete/{id}").hasAuthority("eliminar-user")


                                .requestMatchers("/perfil").hasAuthority("ver-perfil")
                                .requestMatchers("/perfil/edit").hasAuthority("editar-perfil")
                                .requestMatchers("/perfil/update").hasAuthority("editar-perfil")

                                .requestMatchers("/reporte-ventas").hasAuthority("ver-reporte-venta")
                                .requestMatchers("/reporte-ventas-productos").hasAuthority("ver-reporte-venta")
                                .requestMatchers("/reporte-clientes").hasAuthority("ver-reporte-venta")

                                .requestMatchers("/reporte-suministros-productos").hasAuthority("ver-reporte-inventario")
                                .requestMatchers("/reporte-insumos-productos").hasAuthority("ver-reporte-inventario")
                                .requestMatchers("/reporte-inventario").hasAuthority("ver-reporte-inventario")


                                .anyRequest().authenticated() // Requiere autenticación para todas las demás páginas
                )
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/categorias/api/**")
                        .ignoringRequestMatchers("/marcas/api/**")
                        .ignoringRequestMatchers("/presentaciones/api/**")
                        .ignoringRequestMatchers("/clientes/api/**")
                        .ignoringRequestMatchers("/proveedores/api/**")
                        .ignoringRequestMatchers("/crear-lote/**")
                )
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling.accessDeniedPage("/error-403") // Redirige al error personalizado
                )
                .formLogin(formLogin ->
                        formLogin
                                .loginPage("/login") // Página personalizada de login
                                .loginProcessingUrl("/perform_login") // Procesar formulario de login en esta URL
                                //.defaultSuccessUrl("/dashboard", true) // Redirigir a dashboard si el login es exitoso
                                .defaultSuccessUrl("/dashboard?loginSuccess=true", true) // Redirigir a dashboard si el login es exitoso y da un mensaje de viembenida
                                .failureUrl("/login?error=true") // Redirigir a login con error
                                .permitAll()
                )
                .logout(logout ->
                        logout
                                .logoutUrl("/logout") // URL para logout
                                .logoutSuccessUrl("/login?logout=true") // Redirigir a login después de logout
                                .permitAll()
                )
                .userDetailsService(userDetailsService());

        return http.build();
    }

    @Autowired
    private SessionRegistry sessionRegistry;

    public void invalidateSessionsByUsername(String username) {
        List<Object> principals = sessionRegistry.getAllPrincipals();

        for (Object principal : principals) {
            if (principal instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) principal;
                if (userDetails.getUsername().equals(username)) {
                    for (SessionInformation session : sessionRegistry.getAllSessions(principal, false)) {
                        session.expireNow();
                    }
                }
            }
        }
    }
}
