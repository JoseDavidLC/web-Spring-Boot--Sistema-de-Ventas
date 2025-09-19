package com.pastasluciana.mvcjavaweb.system.service;

import com.pastasluciana.mvcjavaweb.system.Repository.CuentaRepository;
import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import com.pastasluciana.mvcjavaweb.system.model.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.DisabledException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {

    @Autowired
    private CuentaRepository cuentaRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Cuenta> optionalCuenta = cuentaRepository.findByEmail(username);

        if (optionalCuenta.isEmpty()) {
            System.out.println("Usuario NO encontrado: " + username);
            throw new UsernameNotFoundException("Usuario no encontrado: " + username);
        }

        Cuenta cuenta = optionalCuenta.get();

        // Verificar si la cuenta está activa (1 = Activa, 0 = Desactivada)
        if (cuenta.getEstado() == 0) {
            System.out.println("Cuenta desactivada: " + username); // Verificación en consola
            //throw new UsernameNotFoundException("Tu cuenta está desactivada. Contacta al administrador.");
            throw new DisabledException("Tu cuenta está desactivada. Contacta al administrador.");
        }
        System.out.println("Usuario autenticado: " + cuenta.getEmail());

        return new User(
                cuenta.getEmail(),
                cuenta.getContraseña(),
                getAuthorities(cuenta)
        );
    }

    private List<GrantedAuthority> getAuthorities(Cuenta cuenta) {
        Role role = cuenta.getRol(); // Obtiene el rol del usuario
        if (role == null) {
            return Collections.emptyList(); // Si no tiene rol, no tiene permisos
        }

        //
        List<GrantedAuthority> authorities = new ArrayList<>();

        // Verificar si el rol tiene permisos
        if (role.getPermisos() != null && !role.getPermisos().isEmpty()) {
            authorities.addAll(role.getPermisos().stream()
                    .map(permiso -> new SimpleGrantedAuthority(permiso.getNombre()))
                    .collect(Collectors.toList()));
        }

        // Agregar el rol como autoridad
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getNombre()));

        // Imprimir permisos en la consola para verificar
        System.out.println("Usuario: " + cuenta.getEmail());
        System.out.println("Rol: " + role.getNombre());
        System.out.println("Permisos asignados: " + authorities);


        return authorities;
    }
}

//return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.getNombre()));
        /*
        // Agregamos tanto el rol como los permisos del rol
        List<GrantedAuthority> authorities = role.getPermisos().stream()
                .map(permiso -> new SimpleGrantedAuthority(permiso.getNombre()))
                .collect(Collectors.toList());

        // También agregamos el rol como "ROLE_NombreRol"
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getNombre()));

         */
