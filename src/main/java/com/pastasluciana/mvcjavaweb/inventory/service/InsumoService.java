package com.pastasluciana.mvcjavaweb.inventory.service;

import com.pastasluciana.mvcjavaweb.inventory.dto.InsumoDTO;
import com.pastasluciana.mvcjavaweb.inventory.model.*;
import com.pastasluciana.mvcjavaweb.inventory.repository.InsumoRepository;
import com.pastasluciana.mvcjavaweb.inventory.repository.LoteRepository;
import com.pastasluciana.mvcjavaweb.inventory.repository.MovimientoInventarioRepository;
import com.pastasluciana.mvcjavaweb.inventory.repository.ProductoRepository;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import com.pastasluciana.mvcjavaweb.system.service.UserSessionService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class InsumoService {

    private final UserSessionService userSessionService;
    private final InsumoRepository insumoRepository;
    private final ProductoRepository productoRepository;
    private final LoteRepository loteRepository;
    private final MovimientoInventarioRepository movimientoInventarioRepository;

    public InsumoService(UserSessionService userSessionService,
                         InsumoRepository insumoRepository,
                         ProductoRepository productoRepository,
                         LoteRepository loteRepository,
                         MovimientoInventarioRepository movimientoInventarioRepository) {
        this.userSessionService = userSessionService;
        this.insumoRepository = insumoRepository;
        this.productoRepository = productoRepository;
        this.loteRepository = loteRepository;
        this.movimientoInventarioRepository = movimientoInventarioRepository;
    }

    public List<Insumo> obtenerTodos(){
        return insumoRepository.findAll();
    }

    public Optional<Insumo> buscarPorId(Long id){
        return  insumoRepository.findById(id);
    }


    private  String generarCodigoInsumoUnico() {
        String codigo;
        do {
            codigo = "IN-" + System.currentTimeMillis();
        } while (insumoRepository.existsByCodigo(codigo));
        return codigo;
    }


    @Transactional
    public Insumo crearInsumo(InsumoDTO dto){

        Empleado empleado = userSessionService.obtenerEmpleadoActual();

        Insumo insumo = new Insumo();
        insumo.setCodigo(generarCodigoInsumoUnico());
        insumo.setEmpleado(empleado);
        insumo.setFechaHora(LocalDateTime.now());
        insumo.setTotal(dto.getTotal());

        List<String> errores = new ArrayList<>();

        // PRIMERA PASADA: VALIDAR STOCK
        for (InsumoDTO.DetalleProductoDTO detalle : dto.getProducto()) {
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

        for (InsumoDTO.DetalleProductoDTO detalle : dto.getProducto()){
            Producto producto = productoRepository.findById(detalle.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
            Lote lote = loteRepository.findById(detalle.getLoteId())
                    .orElseThrow(()-> new  IllegalArgumentException("lote no encontrado"));

            // RESTAR STOCK
            producto.setStockTotal(producto.getStockTotal() - detalle.getCantidad());
            lote.setStockLote(lote.getStockLote() - detalle.getCantidad());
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
            InsumoProducto inp = new InsumoProducto();
            inp.setInsumo(insumo);
            inp.setProducto(producto);
            inp.setLote(lote);
            inp.setCantidad(detalle.getCantidad());
            inp.setPrecioUnidad(detalle.getPrecioUnitario());

            insumo.getProductos().add(inp);
        }

        insumoRepository.save(insumo);

        return insumo;
    }

    @Transactional
    public String cambiarEstado(Long id) {
        // Buscar insumo por ID
        Insumo insumo = insumoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Insumo no encontrado con ID: " + id));

        // Verificamos si la fecha del insumo no corresponde al día actual
        if (!insumo.getFechaHora().toLocalDate().isEqual(LocalDate.now())) {
            if (!insumo.getEstado()) {
                throw new IllegalStateException("No se puede activar el insumo porque su fecha no corresponde al día actual.");
            }
        }

        // Invertimos el estado del insumo (activo <-> inactivo)
        boolean nuevoEstado = !insumo.getEstado();

        // Llamamos al procedimiento almacenado que maneja la actualización del estado del insumo
        insumoRepository.actualizarEstadoInsumo(id, nuevoEstado);

        // Retornamos una respuesta confirmando el cambio de estado
        return "Estado del insumo actualizado correctamente";
    }


}
