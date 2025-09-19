package com.pastasluciana.mvcjavaweb.system.service;

import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import com.pastasluciana.mvcjavaweb.system.Repository.CuentaRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Random;

@Service
public class CuentaService {

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    public Optional<Cuenta> findById(Long id) {
        return cuentaRepository.findById(id);
    }

    public Optional<Cuenta> findByEmail(String email) {
        return cuentaRepository.findByEmail(email);
    }

    public void deleteById(Long id) {
        cuentaRepository.deleteById(id);
    }

    public Cuenta save(Cuenta cuenta) {
        if (cuenta.getEstado() == null) {
            cuenta.setEstado(1); // estado por defecto: activo
        }
        // Encriptar la contraseña antes de guardar
        cuenta.setContraseña(passwordEncoder.encode(cuenta.getContraseña()));
        return cuentaRepository.save(cuenta);
    }



    public Cuenta updateCuenta(Long id, Cuenta nuevaCuenta) {
        Cuenta cuentaExistente = cuentaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada con ID: " + id));



        cuentaExistente.setNombreUser(nuevaCuenta.getNombreUser());
        cuentaExistente.setEmail(nuevaCuenta.getEmail());

        if (!nuevaCuenta.getContraseña().isBlank()) {
            cuentaExistente.setContraseña(passwordEncoder.encode(nuevaCuenta.getContraseña()));
        }

        cuentaExistente.setRol(nuevaCuenta.getRol());
        cuentaExistente.setEstado(nuevaCuenta.getEstado());

        return cuentaRepository.save(cuentaExistente);
    }

    public void cambiarEstado(Long cuentaId) {
        Cuenta cuenta = cuentaRepository.findById(cuentaId)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));

        cuenta.setEstado(cuenta.getEstado() == 1 ? 0 : 1);
        cuentaRepository.save(cuenta);
    }

    /*
    public boolean actualizarPerfil(Long id,
                                    Cuenta datosActualizados,
                                    HttpServletRequest request,
                                    HttpServletResponse response,
                                    Authentication authentication) {

        Cuenta cuentaExistente = cuentaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada con ID: " + id));

        boolean emailChanged    = !cuentaExistente.getEmail()
                .equalsIgnoreCase(datosActualizados.getEmail());
        boolean passwordChanged = !datosActualizados.getContraseña().isBlank();

        cuentaExistente.setNombreUser(datosActualizados.getNombreUser());
        cuentaExistente.setEmail(datosActualizados.getEmail());

        if (passwordChanged) {
            cuentaExistente.setContraseña(
                    passwordEncoder.encode(datosActualizados.getContraseña()));
        }

        cuentaRepository.save(cuentaExistente);

        // --- cierre de sesión si cambió correo o contraseña ---
        if (emailChanged || passwordChanged) {

            // 1) Invalidamos contexto y sesión
            new SecurityContextLogoutHandler().logout(request, response, authentication);

            // 2) Eliminamos cookie remember‑me (si la tienes habilitada)
            Cookie cookie = new Cookie("remember-me", null);
            cookie.setPath("/");
            cookie.setMaxAge(0);
            response.addCookie(cookie);

            return true;   // avisamos que hubo logout
        }
        return false;      // no hubo logout
    }
     */




    public Cuenta actualizarPerfil(Long id, Cuenta datosActualizados, HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        Cuenta cuentaExistente = cuentaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada con ID: " + id));

        boolean emailChanged = !cuentaExistente.getEmail().trim().equals(datosActualizados.getEmail().trim());
        boolean passwordChanged = !datosActualizados.getContraseña().isBlank();

        cuentaExistente.setNombreUser(datosActualizados.getNombreUser());
        cuentaExistente.setEmail(datosActualizados.getEmail());

        if (passwordChanged) {
            cuentaExistente.setContraseña(passwordEncoder.encode(datosActualizados.getContraseña()));
        }

        cuentaRepository.save(cuentaExistente);

        if (emailChanged || passwordChanged) {
            SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();
            logoutHandler.logout(request, response, authentication);
        }

        return cuentaExistente;
    }



    // recuperer contraseña

    public boolean recuperarContrasena(String email) {
        Optional<Cuenta> cuentaOpt = cuentaRepository.findByEmail(email);

        if (cuentaOpt.isPresent()) {
            Cuenta cuenta = cuentaOpt.get();

            // 1. Generar nueva contraseña aleatoria
            String nuevaPassword = generarPasswordAleatoria(10);

            // 2. Encriptar
            String passwordEncriptada = passwordEncoder.encode(nuevaPassword);

            // 3. Guardar nueva contraseña
            cuenta.setContraseña(passwordEncriptada);
            cuentaRepository.save(cuenta);

            // 4. Enviar correo
            String mensaje = "Hola " + cuenta.getNombreUser() + ",\n\nTu nueva contraseña es: " + nuevaPassword + "\n\nPor favor cámbiala al iniciar sesión.";
            emailService.enviarCorreo(
                    cuenta.getEmail(),
                    "Recuperación de contraseña",
                    mensaje
            );

            return true;
        }

        return false;
    }

    private String generarPasswordAleatoria(int longitud) {
        String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < longitud; i++) {
            sb.append(caracteres.charAt(random.nextInt(caracteres.length())));
        }

        return sb.toString();
    }




}
