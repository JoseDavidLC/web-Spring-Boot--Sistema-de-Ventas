package com.pastasluciana.mvcjavaweb.sale.service;

import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import com.pastasluciana.mvcjavaweb.inventory.model.Lote;
import com.pastasluciana.mvcjavaweb.inventory.model.MovimientoInventario;
import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import com.pastasluciana.mvcjavaweb.inventory.repository.LoteRepository;
import com.pastasluciana.mvcjavaweb.inventory.repository.MovimientoInventarioRepository;
import com.pastasluciana.mvcjavaweb.inventory.repository.ProductoRepository;
import com.pastasluciana.mvcjavaweb.sale.dto.VentaDTO;
import com.pastasluciana.mvcjavaweb.sale.enums.EstadoPago;
import com.pastasluciana.mvcjavaweb.sale.enums.EstadoVenta;
import com.pastasluciana.mvcjavaweb.sale.model.Cliente;
import com.pastasluciana.mvcjavaweb.sale.model.Venta;
import com.pastasluciana.mvcjavaweb.sale.model.VentaProducto;
import com.pastasluciana.mvcjavaweb.sale.repository.ClienteRepository;
import com.pastasluciana.mvcjavaweb.sale.repository.VentaRepository;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import com.pastasluciana.mvcjavaweb.system.service.EmailService;
import com.pastasluciana.mvcjavaweb.system.service.UserSessionService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class VentaService {

    @Autowired
    private EmailService emailService;

    private final UserSessionService userSessionService;
    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final LoteRepository loteRepository;
    private final ClienteRepository clienteRepository;
    private final MovimientoInventarioRepository movimientoInventarioRepository;

    public VentaService(VentaRepository ventaRepository,
                        ProductoRepository productoRepository,
                        LoteRepository loteRepository,
                        ClienteRepository clienteRepository,
                        UserSessionService userSessionService,
                        MovimientoInventarioRepository movimientoInventarioRepository) {
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.loteRepository = loteRepository;
        this.clienteRepository = clienteRepository;
        this.userSessionService = userSessionService;
        this.movimientoInventarioRepository = movimientoInventarioRepository;
    }

    public List<Venta> obtenerTodos(){
        return ventaRepository.findAll();
    }

    public Optional<Venta> buscarPorId(Long id){
        return ventaRepository.findById(id);
    }

    public Optional<Venta> findByCodigo(String codigo) {
        return ventaRepository.findByCodigo(codigo);
    }

    public List<Venta> obtenerVentasPorFecha(LocalDate startDate, LocalDate endDate) {
        return ventaRepository.findByFechaHoraBetween(startDate.atStartOfDay(), endDate.atTime(23, 59, 59));
    }

    @Transactional
    public Venta crearVenta(VentaDTO dto){
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new IllegalArgumentException("Cliente no enciontrado"));
        Empleado empleado = userSessionService.obtenerEmpleadoActual();

        Venta venta = new Venta();
        venta.setCodigo(generarCodigoVentaUnico());
        venta.setEmpleado(empleado);
        venta.setCliente(cliente);
        venta.setFechaHora(LocalDateTime.now());
        venta.setDireccion(dto.getDireccion());
        venta.setTotal(dto.getTotal());
        venta.setTotalSaldo(dto.getTotal());
        venta.setEstadoVenta(EstadoVenta.GENERADA);
        venta.setEstadoPago(EstadoPago.PENDIENTE);


        List<String> errores = new ArrayList<>();

        // PRIMERA PASADA: VALIDAR STOCK
        for (VentaDTO.DetalleProductoDTO detalle : dto.getProducto()) {
            Producto producto = productoRepository.findById(detalle.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
            Lote lote = loteRepository.findById(detalle.getLoteId())
                    .orElseThrow(() -> new IllegalArgumentException("Lote no encontrado"));

            if (lote.getStockLote() < detalle.getCantidad()) {
                String nombreProducto = producto.getNombre();
                String nombrePresentacion = producto.getPresentacion() != null
                        ? producto.getPresentacion().getCaracteristica().getNombre()
                        : "Sin presentación";

                errores.add("Stock insuficiente para el producto: "
                        + nombreProducto + " (" + nombrePresentacion + "), en el lote: " + lote.getNombre());
            }

        }
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.join("</br>", errores));
        }

        for (VentaDTO.DetalleProductoDTO detalle : dto.getProducto()){
            Producto producto = productoRepository.findById(detalle.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
            Lote lote = loteRepository.findById(detalle.getLoteId())
                    .orElseThrow(()-> new  IllegalArgumentException("lote no encontrado"));

            // RESTAR STOCK
            lote.setStockLote(lote.getStockLote() - detalle.getCantidad());
            producto.setStockTotal(producto.getStockTotal() - detalle.getCantidad());
            producto.setEstadoStock(producto.getStockTotal() >= 15);
            lote.setEstado(lote.getStockLote() > 0);

            MovimientoInventario movimiento = new MovimientoInventario();
            movimiento.setTipoMovimiento("Salida");
            movimiento.setCantidad(detalle.getCantidad());
            movimiento.setLote(lote.getNombre());
            movimiento.setProducto(producto);
            movimiento.setFechaHora(LocalDateTime.now());

            movimientoInventarioRepository.save(movimiento);

            //Guarda en la relacion
            VentaProducto vp = new VentaProducto();
            vp.setVenta(venta);
            vp.setProducto(producto);
            vp.setLote(lote);
            vp.setCantidad(detalle.getCantidad());
            vp.setPrecioUnidad(detalle.getPrecioUnitario());

            venta.getProductos().add(vp);
        }

        ventaRepository.save(venta);

        String emailDestino = venta.getCliente().getDatosPersona().getEmail();
        String asunto = "Compra generada con exito " + venta.getCodigo();
        String mensaje = "Estimado cliente,\n\n" +
                "La compra con codigo" + venta.getCodigo() + "se a generado con exito.\n" +
                "Puede consultar los detalles en el siguiente enlace con el codigo de compra :\n\n" +
                "http://localhost:8080/consultas-venta/consultar";

        emailService.enviarCorreo(emailDestino, asunto, mensaje);

        return venta;  // Devolver la venta recién creada

    }


    private String generarCodigoVentaUnico() {
        String codigo;
        do {
            codigo = "VNT-" + System.currentTimeMillis();
        } while (ventaRepository.existsByCodigo(codigo));
        return codigo;
    }

    @Transactional
    public void procesarVenta(Long id) throws IllegalStateException,IllegalAccessException{
        Optional<Venta> optional = ventaRepository.findById(id);

        if (optional.isEmpty()) {
            throw new IllegalStateException("Venta no encontrada.");
        }

        Venta venta = optional.get();


        if (!venta.getEstado()){
            throw new IllegalAccessException("Esta venta está anulada.");
        }

        if (venta.getEstadoVenta() != EstadoVenta.GENERADA) {
            throw new IllegalStateException("Esta venta no se puede gestionar porque ya fue procesada o enviada.");
        }

        venta.setEstadoVenta(EstadoVenta.PROCESADA);
        ventaRepository.save(venta);

        String emailDestino = venta.getCliente().getDatosPersona().getEmail();
        String asunto = "Compra en alistamiento" + venta.getCodigo();
        String mensaje = "Estimado cliente, \n\n" +
                "Gracias por su compra. Le informamos que su compra está siendo procesada y se le notificará cuando sea enviada. " +
                "Puede consultar los detalles de su compra y el estado de la misma utilizando el siguiente enlace, con su código de venta: \n\n" +
                "http://localhost:8080/consultas-venta/consultar?codigoVenta=" + venta.getCodigo() + "\n\n" +
                "Saludos cordiales,\n" +
                "[Pastas Luciana]";

        emailService.enviarCorreo(emailDestino, asunto, mensaje);
    }

    @Transactional
    public void enviarVenta(Long id)throws IllegalStateException, IllegalAccessException{

        Optional<Venta> optional = ventaRepository.findById(id);

        if (optional.isEmpty()) {
            throw new IllegalStateException("Venta no encontrada.");
        }
        Venta venta = optional.get();

        if (!venta.getEstado()){
            throw new IllegalAccessException("Esta venta está anulada.");
        }

        if (venta.getEstadoVenta() != EstadoVenta.PROCESADA) {
            throw new IllegalStateException("Esta venta no se puede enviar porque ya fue enviada o no a sido procesada.");
        }

        venta.setEstadoVenta(EstadoVenta.ENVIADA);
        ventaRepository.save(venta);

        // Ahora enviar el correo al cliente informando que la compra ha sido enviada
        String emailDestino = venta.getCliente().getDatosPersona().getEmail();
        String asunto = "Compra enviada - " + venta.getCodigo();
        String mensaje = "Estimado cliente,\n\n" +
                "¡Nos complace informarle que su compra con el código de venta " + venta.getCodigo() + " ha sido enviada! " +
                "Actualmente está en camino y pronto llegará a su destino.\n\n" +
                "Por favor, una vez que reciba su compra, le pedimos que confirme la recepción ingresando al siguiente enlace:\n" +
                "http://www.tuempresa.com/consultas-venta/consultar?codigoVenta=" + venta.getCodigo() + "\n\n" +
                "Agradecemos su confianza en nuestros servicios. Si tiene alguna pregunta, no dude en contactarnos.\n\n" +
                "Saludos cordiales,\n" +
                "[Pastas Luciana]";

        emailService.enviarCorreo(emailDestino, asunto, mensaje);

    }

    @Transactional
    public void recibirVenta(Long id)throws IllegalStateException{

        Optional<Venta> optional = ventaRepository.findById(id);

        if (optional.isEmpty()) {
            throw new IllegalStateException("Venta no encontrada.");
        }
        Venta venta = optional.get();

        venta.setEstadoVenta(EstadoVenta.RECIBIDA);
        ventaRepository.save(venta);
        // Ahora enviar el correo al cliente informando que la compra ha sido enviada
        String emailDestino = venta.getCliente().getDatosPersona().getEmail();
        String asunto = "Confirmacion de recibido - " + venta.getCodigo();
        String mensaje = "Hola,\n\n" +
                "Gracias por confirmar la entrega de tu compra #" + venta.getCodigo() + ". " +
                "Nos alegra saber que todo llegó correctamente.\n\n" +
                "Puedes ver los detalles aquí:\n" +
                "http://www.tuempresa.com/consultas-venta/consultar?codigoVenta=" + venta.getCodigo() + "\n\n" +
                "¡Gracias por tu confianza!\n" +
                "El equipo de [Pastas Luciana]";


        emailService.enviarCorreo(emailDestino, asunto, mensaje);

    }

    // Método para verificar todas las ventas activas con estado ENVIADA y cambiarlas a RECIBIDA
    //Metodo para verificar todas las ventas activas con estado Enviada y cambiarlas a recivida
    @Scheduled(cron = "0 0 0 */2 * ?") // Ejecutar cada 2 días a medianoche
    @Transactional
    public void actualizarVentasARecibida() {
        LocalDateTime ahora = LocalDateTime.now();

        // Buscar todas las ventas activas con estadoVenta ENVIADA
        List<Venta> ventasEnviadas = ventaRepository.findByEstadoTrueAndEstadoVentaAndFechaHoraBefore(
                EstadoVenta.ENVIADA, ahora);

        // Cambiar el estado de las ventas a RECIBIDA
        for (Venta venta : ventasEnviadas) {
            venta.setEstadoVenta(EstadoVenta.RECIBIDA);
            ventaRepository.save(venta);

            // Enviar correo de confirmación de entrega
            String emailDestino = venta.getCliente().getDatosPersona().getEmail();
            String asunto = "Confirmación de recibido - " + venta.getCodigo();
            String mensaje = "Hola,\n\n" +
                    "Gracias por confirmar la entrega de tu compra #" + venta.getCodigo() + ". " +
                    "Nos alegra saber que todo llegó correctamente.\n\n" +
                    "Puedes ver los detalles aquí:\n" +
                    "http://www.tuempresa.com/consultas-venta/consultar?codigoVenta=" + venta.getCodigo() + "\n\n" +
                    "¡Gracias por tu confianza!\n" +
                    "El equipo de [Pastas Luciana]";

            emailService.enviarCorreo(emailDestino, asunto, mensaje);
        }
    }


    @Transactional
    public String cambiarEstado(Long id) {
        return ventaRepository.findById(id).map(venta -> {
            boolean nuevoEstado = !venta.getEstado(); // cambiar estado
            EstadoVenta estadoVenta = venta.getEstadoVenta(); // enum: GENERADA, PROCESADA, etc.
            String codigo = venta.getCodigo();
            String emailDestino = venta.getCliente().getDatosPersona().getEmail();
            String asunto;
            String cuerpo;
            String mensaje;

            // Cambiar estado y guardar
            venta.setEstado(nuevoEstado);
            ventaRepository.save(venta);

            // Llamar a procedimiento para actualizar stock
            ventaRepository.actualizarEstadoVenta(venta.getId(), nuevoEstado ? 1 : 0);

            // Notificación según estado anterior y nuevoEstado
            switch (estadoVenta) {
                case GENERADA:
                    if (!nuevoEstado) {
                        asunto = "Venta generada anulada: " + codigo;
                        cuerpo = "Estimado cliente,\n\nLa venta generada con código " + codigo +
                                " ha sido anulada. Si esto fue un error, por favor contáctenos.\n\nSaludos.";
                        mensaje = "Venta generada anulada, stock ajustado y cliente notificado.";
                    } else {
                        asunto = "Venta generada reactivada: " + codigo;
                        cuerpo = "Estimado cliente,\n\nLa venta con código " + codigo +
                                " ha sido reactivada y será procesada próximamente.\n\nGracias por su preferencia.";
                        mensaje = "Venta generada reactivada, stock ajustado y cliente notificado.";
                    }
                    emailService.enviarCorreo(emailDestino, asunto, cuerpo);
                    break;

                case PROCESADA:
                    if (!nuevoEstado) {
                        asunto = "Venta procesada anulada: " + codigo;
                        cuerpo = "Estimado cliente,\n\nLamentamos informarle que la venta con código " + codigo +
                                " ha sido anulada por motivos operativos. El stock ha sido ajustado.\n\nGracias por su comprensión.";
                        mensaje = "Venta procesada anulada, stock ajustado y cliente notificado.";
                    } else {
                        asunto = "Venta procesada reactivada: " + codigo;
                        cuerpo = "Estimado cliente,\n\nLa venta con código " + codigo +
                                " ha sido reactivada y se encuentra nuevamente en proceso.\n\nGracias por su paciencia.";
                        mensaje = "Venta procesada reactivada, stock ajustado y cliente notificado.";
                    }
                    emailService.enviarCorreo(emailDestino, asunto, cuerpo);
                    break;

                case ENVIADA:
                    // Si también deseas notificar ventas ENVIADAS:
                    if (!nuevoEstado) {
                        asunto = "Venta enviada anulada: " + codigo;
                        cuerpo = "Estimado cliente,\n\nLa venta con código " + codigo +
                                " fue cancelada después de haber sido enviada. Nos pondremos en contacto con usted para coordinar la devolución.\n\nDisculpe las molestias.";
                        mensaje = "Venta enviada anulada, stock ajustado y cliente notificado.";
                    } else {
                        asunto = "Venta enviada reactivada: " + codigo;
                        cuerpo = "Estimado cliente,\n\nLa venta con código " + codigo +
                                " ha sido reactivada y será entregada según lo acordado.\n\nGracias por su comprensión.";
                        mensaje = "Venta enviada reactivada, stock ajustado y cliente notificado.";
                    }
                    emailService.enviarCorreo(emailDestino, asunto, cuerpo);
                    break;

                default:
                    mensaje = "Se ha cambiado el estado y ajustado el stock correctamente.";
            }

            return mensaje;

        }).orElseThrow(() -> new IllegalStateException("Venta no encontrada."));
    }


    // Método para enviar correos masivos de recordatorio de pago pendiente
    public void enviarRecordatoriosDePagosPendientes() {
        // Buscar las ventas con estado de pago pendiente
        List<Venta> ventasPendientes = ventaRepository.findByEstadoPago(EstadoPago.PENDIENTE);

        for (Venta venta : ventasPendientes) {
            // Obtener los datos del cliente
            Cliente cliente = venta.getCliente();
            DatosPersona datosPersona = cliente.getDatosPersona();

            // Crear mensaje del correo
            String mensaje = "Estimado/a " + datosPersona.getRazonSocial() + ",\n\n"
                    + "Le recordamos que tiene un pago pendiente de " + venta.getTotalSaldo() + ".\n"
                    + "Código de la venta: " + venta.getCodigo() + "\n"  // Aquí agregamos el código de la venta
                    + "Por favor, realice el pago a la brevedad para evitar inconvenientes.\n\n"
                    + "Gracias por confiar en nosotros.\n\n"
                    + "Saludos cordiales,\n"
                    + "Pastas Luciana";

            // Enviar correo
            emailService.enviarCorreo(datosPersona.getEmail(), "Recordatorio de pago pendiente", mensaje);
        }
    }

    public void enviarRecordatorioPago(Long ventaId) {
        // Buscar la venta
        Optional<Venta> optionalVenta = ventaRepository.findById(ventaId);

        if (optionalVenta.isEmpty()) {
            throw new IllegalStateException("Venta no encontrada.");
        }

        Venta venta = optionalVenta.get();

        // Verificar si el estado de pago es PENDIENTE
        if (venta.getEstadoPago() != EstadoPago.PENDIENTE) {
            throw new IllegalStateException("La venta no tiene pago pendiente.");
        }

        // Obtener el cliente
        Cliente cliente = venta.getCliente();
        DatosPersona datosPersona = cliente.getDatosPersona();

        // Crear el mensaje para el correo
        String mensaje = "Estimado/a " + datosPersona.getRazonSocial() + ",\n\n"
                + "Le recordamos que tiene un pago pendiente de " + venta.getTotalSaldo() + ".\n"
                + "Código de la venta: " + venta.getCodigo() + "\n"
                + "Por favor, realice el pago a la brevedad para evitar inconvenientes.\n\n"
                + "Gracias por confiar en nosotros.\n\n"
                + "Saludos cordiales,\n"
                + "Pastas Luciana";

        // Enviar correo de recordatorio
        emailService.enviarCorreo(datosPersona.getEmail(), "Recordatorio de pago pendiente", mensaje);
    }



}
