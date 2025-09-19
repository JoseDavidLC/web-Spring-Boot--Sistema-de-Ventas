package com.pastasluciana.mvcjavaweb.sale.service;

import com.pastasluciana.mvcjavaweb.sale.enums.EstadoPago;
import com.pastasluciana.mvcjavaweb.sale.model.Cliente;
import com.pastasluciana.mvcjavaweb.sale.model.RegistroPago;
import com.pastasluciana.mvcjavaweb.sale.model.Venta;
import com.pastasluciana.mvcjavaweb.sale.repository.RegistroPagoRepository;
import com.pastasluciana.mvcjavaweb.sale.repository.VentaRepository;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import com.pastasluciana.mvcjavaweb.system.service.EmailService;
import com.pastasluciana.mvcjavaweb.system.service.UserSessionService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class RegistroPagoService {

    @Autowired
    private RegistroPagoRepository registroPagoRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private EmailService emailService;

    public Optional<RegistroPago> findById(Long id) {
        return registroPagoRepository.findById(id);
    }


    @Transactional
    public void crearPago(Long ventaId, BigDecimal abono, String descripcion) {
        if (abono.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El abono debe ser mayor a 0.");
        }

        Venta venta = ventaRepository.findById(ventaId)
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada"));

        Empleado empleado = userSessionService.obtenerEmpleadoActual();

        if (abono.compareTo(venta.getTotalSaldo()) > 0) {
            throw new IllegalArgumentException("El abono no puede ser mayor al saldo de la venta.");
        }

        if (!venta.getEstado()){
            throw new IllegalArgumentException("No se puede registra un abono por q la venta esta anulada.");
        }



        RegistroPago pago = new RegistroPago();
        pago.setVenta(venta);
        pago.setFechaHora(LocalDateTime.now());
        pago.setAbono(abono);
        pago.setDescripcion(descripcion);
        pago.setEstado(true);
        pago.setEmpleado(empleado);

        //venta.setTotalSaldo(venta.getTotalSaldo().subtract(abono));
        // Actualizar el saldo de la venta
        BigDecimal nuevoSaldo = venta.getTotalSaldo().subtract(abono);
        venta.setTotalSaldo(nuevoSaldo);

        // Cambiar estadoPago si se pagó todo
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) == 0) {
            venta.setEstadoPago(EstadoPago.CANCELADO);
        }

        registroPagoRepository.save(pago);
        ventaRepository.save(venta);

        // Enviar correo de confirmación de pago al cliente
        Cliente cliente = venta.getCliente();
        String emailCliente = cliente.getDatosPersona().getEmail();
        String mensaje = "Estimado/a " + cliente.getDatosPersona().getRazonSocial() + ",\n\n"
                + "Le informamos que hemos recibido un abono de " + abono + " en la venta con código " + venta.getCodigo() + ".\n"
                + "Saldo actual pendiente: " + venta.getTotalSaldo() + ".\n\n"
                + "Gracias por su pago.\n\n"
                + "Saludos cordiales,\n"
                + "Pastas Luciana";

        emailService.enviarCorreo(emailCliente, "Confirmación de Pago", mensaje);


    }


    @Transactional
    public RegistroPago cambiarEstadoPago(Long pagoId) {
        RegistroPago pago = registroPagoRepository.findById(pagoId)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado"));

        Venta venta = pago.getVenta();
        boolean nuevoEstado = !pago.getEstado();
        BigDecimal saldoActual = venta.getTotalSaldo();
        BigDecimal abono = pago.getAbono();

        if (nuevoEstado) { // Activando el pago: restar abono
            if (saldoActual.compareTo(abono) < 0) {
                throw new IllegalArgumentException("No se puede activar el pago porque el saldo actual es menor al abono.");
            }
            venta.setTotalSaldo(saldoActual.subtract(abono));
        } else { // Anulando el pago: sumar abono
            BigDecimal saldoMaximo = venta.getTotal();
            if (saldoActual.add(abono).compareTo(saldoMaximo) > 0) {
                throw new IllegalArgumentException("No se puede desactivar el pago porque el saldo excedería el total de la venta.");
            }
            venta.setTotalSaldo(saldoActual.add(abono));
        }

        pago.setEstado(nuevoEstado);

        // Actualizar estado del pago según saldo restante
        if (venta.getTotalSaldo().compareTo(BigDecimal.ZERO) == 0) {
            venta.setEstadoPago(EstadoPago.CANCELADO);
        } else {
            venta.setEstadoPago(EstadoPago.PENDIENTE);
        }

        registroPagoRepository.save(pago);
        ventaRepository.save(venta);

        // Enviar correo de confirmación de pago al cliente
        Cliente cliente = venta.getCliente();
        String emailCliente = cliente.getDatosPersona().getEmail();
        String mensaje = "Estimado/a " + cliente.getDatosPersona().getRazonSocial() + ",\n\n"
                + "Se ha " + (nuevoEstado ? "activado" : "anulado") + " un abono de " + abono + " en la venta con código " + venta.getCodigo() + ".\n"
                + "Saldo actual pendiente: " + venta.getTotalSaldo() + ".\n\n"
                + "Gracias por su atención.\n\n"
                + "Saludos cordiales,\n"
                + "Pastas Luciana";

        emailService.enviarCorreo(emailCliente, "Actualización de Pago", mensaje);


        return pago; // ✅ esto soluciona el error del controller
    }



    /*
    @Transactional
    public void cambiarEstadoPago(Long pagoId) {
        RegistroPago pago = registroPagoRepository.findById(pagoId)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado"));

        Venta venta = pago.getVenta();

        boolean nuevoEstado = !pago.getEstado();

        if (nuevoEstado) { // Activando pago: restar abono
            BigDecimal saldoActual = venta.getTotalSaldo();
            BigDecimal abono = pago.getAbono();

            if (saldoActual.compareTo(abono) < 0) {
                throw new IllegalArgumentException("No se puede activar el pago porque el saldo actual es menor al abono.");
            }

            venta.setTotalSaldo(saldoActual.subtract(abono));
        } else { // Desactivando pago: sumar abono
            BigDecimal saldoActual = venta.getTotalSaldo();
            BigDecimal abono = pago.getAbono();

            BigDecimal saldoMaximo = venta.getTotal(); // suponiendo que tienes un método getTotal()

            if (saldoActual.add(abono).compareTo(saldoMaximo) > 0) {
                throw new IllegalArgumentException("No se puede desactivar el pago porque el saldo excedería el total de la venta.");
            }

            venta.setTotalSaldo(saldoActual.add(abono));
        }

        pago.setEstado(nuevoEstado);

        // Actualizar estadoPago según el nuevo saldo
        if (venta.getTotalSaldo().compareTo(BigDecimal.ZERO) == 0) {
            venta.setEstadoPago(EstadoPago.CANCELADO);
        } else {
            venta.setEstadoPago(EstadoPago.PENDIENTE);
        }

        registroPagoRepository.save(pago);
        ventaRepository.save(venta);
    }
     */



    /*
    @Transactional
    public void cambiarEstadoPago(Long pagoId) {
        RegistroPago pago = registroPagoRepository.findById(pagoId)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado"));

        Venta venta = pago.getVenta();

        // Cambiar estado
        boolean nuevoEstado = !pago.getEstado();
        pago.setEstado(nuevoEstado);

        // Ajustar saldo
        if (nuevoEstado) {
            venta.setTotalSaldo(venta.getTotalSaldo().subtract(pago.getAbono()));
        } else {
            venta.setTotalSaldo(venta.getTotalSaldo().add(pago.getAbono()));
        }

        registroPagoRepository.save(pago);
        ventaRepository.save(venta);
    }
     */
}

