package com.pastasluciana.mvcjavaweb.inventory.service;


import com.pastasluciana.mvcjavaweb.inventory.dto.SuministroDTO;
import com.pastasluciana.mvcjavaweb.inventory.enums.EstadoSuministro;
import com.pastasluciana.mvcjavaweb.inventory.model.*;
import com.pastasluciana.mvcjavaweb.inventory.repository.*;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import com.pastasluciana.mvcjavaweb.system.service.EmailService;
import com.pastasluciana.mvcjavaweb.system.service.UserSessionService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SuministroService {

    @Autowired
    private EmailService emailService;

    private final UserSessionService userSessionService;
    private final SuministroRepository suministroRepository;
    private final ProductoRepository productoRepository;
    private final LoteRepository loteRepository;
    private final ProveedorRepository proveedorRepository;
    private final MovimientoInventarioRepository movimientoInventarioRepository;

    public SuministroService(UserSessionService userSessionService,
                             SuministroRepository suministroRepository,
                             ProductoRepository productoRepository,
                             LoteRepository loteRepository,
                             ProveedorRepository proveedorRepository,
                             MovimientoInventarioRepository movimientoInventarioRepository) {
        this.userSessionService = userSessionService;
        this.suministroRepository = suministroRepository;
        this.productoRepository = productoRepository;
        this.loteRepository = loteRepository;
        this.proveedorRepository = proveedorRepository;
        this.movimientoInventarioRepository = movimientoInventarioRepository;
    }

    public List<Suministro> obtenerTodos() {
        return suministroRepository.findAll();
    }

    public Optional<Suministro> buscarPorId(Long id){
        return suministroRepository.findById(id);
    }

    public Optional<Suministro> findByCodigo(String codigo) {
        return suministroRepository.findByCodigo(codigo);
    }

    @Transactional
    public Suministro crearSuministro(SuministroDTO dto){
        Proveedor proveedor = proveedorRepository.findById(dto.getProveedorId())
                .orElseThrow(() -> new  IllegalArgumentException("Proveedor no encontrado"));
        Empleado empleado = userSessionService.obtenerEmpleadoActual();

        Suministro suministro = new Suministro();
        suministro.setCodigo(generarCodigoSuministroUnico());
        suministro.setProveedor(proveedor);
        suministro.setEmpleado(empleado);
        suministro.setFechaHora(LocalDateTime.now());
        suministro.setTotal(dto.getTotal());
        suministro.setTipoSuministro(dto.getTipo_suministro());

        // Establece el estado según el tipo de suministro
        if (dto.getTipo_suministro().equalsIgnoreCase("INSUMO")) {
            suministro.setEstadoSuministro(EstadoSuministro.GENERADA);
        } else if (dto.getTipo_suministro().equalsIgnoreCase("VENTA")) {
            suministro.setEstadoSuministro(EstadoSuministro.PROCESADA);
        } else {
            throw new IllegalArgumentException("Tipo de suministro no válido: " + dto.getTipo_suministro());
        }

        for (SuministroDTO.DetalleProductoDTO detalle : dto.getProducto()){
            Producto producto = productoRepository.findById(detalle.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
            Lote lote = loteRepository.findById(detalle.getLoteId())
                    .orElseThrow(()-> new  IllegalArgumentException("lote no encontrado"));


            // Si es tipo "VENTA", actualiza stock y registra movimiento
            if (dto.getTipo_suministro().equalsIgnoreCase("VENTA")) {
                producto.setStockTotal(producto.getStockTotal() + detalle.getCantidad());
                lote.setStockLote(lote.getStockLote() + detalle.getCantidad());
                producto.setEstadoStock(producto.getStockTotal() >= 15);
                lote.setEstado(lote.getStockLote() > 0);

                MovimientoInventario movimiento = new MovimientoInventario();
                movimiento.setTipoMovimiento("Entrada");
                movimiento.setCantidad(detalle.getCantidad());
                movimiento.setLote(lote.getNombre());
                movimiento.setProducto(producto);
                movimiento.setFechaHora(LocalDateTime.now());

                movimientoInventarioRepository.save(movimiento);
            }


            //Guarda en la relacion
            SuministroProducto sp = new SuministroProducto();
            sp.setSuministro(suministro);
            sp.setProducto(producto);
            sp.setLote(lote);
            sp.setCantidad(detalle.getCantidad());
            sp.setPrecioUnidad(detalle.getPrecioUnitario());

            suministro.getProductos().add(sp);
        }

        suministroRepository.save(suministro);

        return suministro;
    }

    private String generarCodigoSuministroUnico() {
        String codigo;
        do {
            codigo = "OS-" + System.currentTimeMillis();
        } while (suministroRepository.existsByCodigo(codigo));
        return codigo;
    }



    @Transactional
    public void solicitarSuministro(Long id) throws IllegalStateException, IllegalAccessException {
        Optional<Suministro> optional = suministroRepository.findById(id);

        if (optional.isEmpty()) {
            throw new IllegalStateException("Suministro no encontrado.");
        }

        Suministro suministro = optional.get();

        if (!suministro.getEstado()) {
            throw new IllegalAccessException("Este suministro está anulado.");
        }

        if (suministro.getEstadoSuministro() != EstadoSuministro.GENERADA) {
            throw new IllegalStateException("Este suministro no se puede gestionar porque ya fue procesado o solicitado.");
        }

        suministro.setEstadoSuministro(EstadoSuministro.SOLICITADA);
        suministroRepository.save(suministro);

        String emailDestino = suministro.getProveedor().getDatosPersona().getEmail();
        String asunto = "Solicitud de Insumos: " + suministro.getCodigo();
        String mensaje = "Estimado proveedor,\n\n" +
                "Nos dirigimos a usted para solicitar los insumos correspondientes al suministro con código " + suministro.getCodigo() + ".\n" +
                "Agradeceríamos su pronta gestión y envío de los insumos solicitados. Puede consultar los detalles completos de esta solicitud en el siguiente enlace:\n\n" +
                "http://localhost:8080/consultas-insumo/consultar-suministro/" + suministro.getCodigo() + "\n\n" +
                "Quedamos atentos a su respuesta y agradecemos su colaboración.\n\n" +
                "Saludos cordiales,\n" +
                "[Pastas Luciana]";

        emailService.enviarCorreo(emailDestino, asunto, mensaje);
    }


    @Transactional
    public void procesarSuministro(Long id) throws IllegalStateException, IllegalAccessException {
        Optional<Suministro> optional = suministroRepository.findById(id);

        if (optional.isEmpty()) {
            throw new IllegalStateException("Suministro no encontrado.");
        }

        Suministro suministro = optional.get();

        if (!suministro.getEstado()) {
            throw new IllegalAccessException("Este suministro está anulado.");
        }

        if (suministro.getEstadoSuministro() != EstadoSuministro.SOLICITADA) {
            throw new IllegalStateException("Este suministro no se puede procesar porque ya fue procesado o aún no ha sido solicitado.");
        }

        // Llamada al procedimiento almacenado
        suministroRepository.ejecutarProcedimientoProcesarOrdenSuministro(suministro.getId());

        // Cambiar estado a PROCESADA
        suministro.setEstadoSuministro(EstadoSuministro.PROCESADA);
        suministroRepository.save(suministro);

        String emailDestino = suministro.getProveedor().getDatosPersona().getEmail();
        String asunto = "Suministro procesado: " + suministro.getCodigo();
        String mensaje = "Estimado proveedor,\n\n" +
                "El suministro con código " + suministro.getCodigo() + " ha sido recibido correctamente.\n" +
                "Puede consultar los detalles en el siguiente enlace:\n\n" +
                "http://localhost:8080/consultas-insumo/consultar-suministro/" + suministro.getCodigo();

        emailService.enviarCorreo(emailDestino, asunto, mensaje);

    }


    @Transactional
    public String cambiarEstado(Long id) {
        return suministroRepository.findById(id).map(suministro -> {
            boolean nuevoEstado = !suministro.getEstado();
            EstadoSuministro estadoSuministro = suministro.getEstadoSuministro();
            String codigo = suministro.getCodigo();
            String emailDestino = suministro.getProveedor().getDatosPersona().getEmail();
            String asunto;
            String cuerpo;

            String mensaje = "El estado del suministro ha sido " + (nuevoEstado ? "activado" : "anulado") + " correctamente.";

            switch (estadoSuministro) {
                case GENERADA:
                    suministro.setEstado(nuevoEstado);
                    suministroRepository.save(suministro);
                    return mensaje;

                case SOLICITADA:
                    suministro.setEstado(nuevoEstado);
                    suministroRepository.save(suministro);

                    if (!nuevoEstado) {
                        asunto = "Solicitud de suministro cancelada: " + codigo;
                        cuerpo = "Estimado proveedor,\n\nLa solicitud del suministro con código " + codigo +
                                " ha sido cancelada y ya no se requiere.\n\nGracias por su atención.";
                        mensaje = "El suministro ha sido anulado y se notificó al proveedor.";
                    } else {
                        asunto = "Solicitud de suministro reactivada: " + codigo;
                        cuerpo = "Estimado proveedor,\n\nLa solicitud del suministro con código " + codigo +
                                " ha sido reactivada. Por favor, proceda según lo coordinado anteriormente.\n\nGracias por su atención.";
                        mensaje = "El suministro ha sido reactivado y se notificó al proveedor.";
                    }

                    emailService.enviarCorreo(emailDestino, asunto, cuerpo);
                    return mensaje;

                case PROCESADA:
                    suministro.setEstado(nuevoEstado);
                    suministroRepository.save(suministro);
                    suministroRepository.actualizarEstadoOrdenSuministro(suministro.getId(), nuevoEstado ? 1 : 0);

                    if(suministro.getTipoSuministro().equalsIgnoreCase("INSUMO") && !nuevoEstado)
                    {
                        asunto = "Solicitud de suministro no admitida: " + codigo;
                        cuerpo = "Estimado proveedor,\n\nLa solicitud del suministro con código " + codigo +
                                " ha sido devuelta. Por favor, proceda según lo coordinado anteriormente.\n\nGracias por su atención.";
                        emailService.enviarCorreo(emailDestino, asunto, cuerpo);
                        mensaje = "El suministro ha sido anulado y se notificó al proveedor y ajustado el stock correctamente";

                    } else if (suministro.getTipoSuministro().equalsIgnoreCase("INSUMO") && nuevoEstado) {
                        asunto = "Solicitud de suministro de reposicion: " + codigo;
                        cuerpo = "Estimado proveedor,\n\nLa solicitud del suministro con código " + codigo +
                                " ha sido recibida a conformidad.\n\nGracias por su atención.";
                        emailService.enviarCorreo(emailDestino, asunto, cuerpo);
                        mensaje = "El suministro ha sido anulado y se notificó al proveedor y ajustado el stock correctamente.";
                    }

                    if (mensaje == null || mensaje.isEmpty()) {
                        mensaje = "Se ha cambiado el estado y ajustado el stock correctamente.";
                    }
                    return mensaje;


                default:
                    throw new IllegalStateException("Estado del suministro desconocido.");
            }
        }).orElseThrow(() -> new IllegalStateException("Suministro no encontrado."));
    }



    public void eliminar(Long id) {
        // Verificar si el suministro está en estado "GENERADA"
        Optional<Suministro> suministroOptional = suministroRepository.findById(id);
        if (suministroOptional.isPresent()) {
            Suministro suministro = suministroOptional.get();
            if (suministro.getEstadoSuministro() == EstadoSuministro.GENERADA) {
                // El estado es GENERADA, se puede eliminar
                suministroRepository.deleteById(id);
            } else {
                throw new IllegalStateException("El suministro no puede eliminarse porque no está en estado GENERADA");
            }
        } else {
            throw new IllegalArgumentException("Suministro no encontrado");
        }
    }









}
