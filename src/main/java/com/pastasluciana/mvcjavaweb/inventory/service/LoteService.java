package com.pastasluciana.mvcjavaweb.inventory.service;

import com.pastasluciana.mvcjavaweb.inventory.model.Lote;
import com.pastasluciana.mvcjavaweb.inventory.repository.LoteRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class LoteService {

    private final LoteRepository loteRepository;

    @Autowired
    public LoteService(LoteRepository loteRepository) {
        this.loteRepository = loteRepository;
    }

    // Crear un nuevo lote
    public Lote crearLote(Lote lote) {
        if (lote.getStockLote() == null) {
            lote.setStockLote(0);
        }
        return loteRepository.save(lote);
    }

    // Actualizar un lote existente
    public Optional<Lote> actualizarLote(Long id, Lote loteActualizado) {
        return loteRepository.findById(id).map(lote -> {
            lote.setNombre(loteActualizado.getNombre());
            lote.setFechaVencimiento(loteActualizado.getFechaVencimiento());
            lote.setProducto(loteActualizado.getProducto());
            // stock no se actualiza aquí
            return loteRepository.save(lote);
        });
    }

    // Obtener todos los lotes
    public List<Lote> listarTodos() {
        return loteRepository.findAll();
    }

    public  List<Lote> optenerLotesActivos(){
        return  loteRepository.findByEstadoTrue();
    }

    // Obtener un lote por su ID
    public Optional<Lote> buscarPorId(Long id) {
        return loteRepository.findById(id);
    }

    // Eliminar un lote por ID
    public void eliminar(Long id) {
        loteRepository.deleteById(id);
    }

    // Verificar lotes vencidos diariamente
    @Scheduled(cron = "0 0 0 * * ?") // Esto ejecuta el método todos los días a medianoche
    public void verificarLotesVencidos() {
        LocalDate hoy = LocalDate.now();

        // Buscar los lotes activos cuya fecha de vencimiento haya pasado
        List<Lote> lotesVencidos = loteRepository.findByEstadoTrueAndFechaVencimientoBefore(hoy);

        for (Lote lote : lotesVencidos) {
            // Cambiar el estado de los lotes vencidos
            cambiarEstado(lote.getId());
        }
    }

    // Cambiar estado activo/inactivo
    @Transactional
    public void cambiarEstado(Long id) {
        Lote lote = loteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lote no encontrado con ID: " + id));

        // Verificamos si el lote está vencido antes de cambiar su estado
        if (lote.getFechaVencimiento().isBefore(LocalDate.now())) {
            if (!lote.getEstado()) {
                throw new IllegalStateException("No se puede activar el lote porque está vencido.");
            }
        }
        // Invertimos el estado actual (true -> false, false -> true)
        boolean nuevoEstado = !lote.getEstado();

        // Llamamos al procedimiento que:
        // - actualiza el estado del lote en la base de datos
        // - ajusta el stock del producto asociado
        // - registra movimiento en inventario
        loteRepository.actualizarStockYEstadoLote(id, nuevoEstado);
    }

    public boolean tieneRegistrosAsociados(Long idLote) {
        return loteRepository.existsInSuministroProducto(idLote) || loteRepository.existsInVentaProducto(idLote)|| loteRepository.existsInsumoProducto(idLote);
    }


    public List<Lote> obtenerLotesProximosAVencer(LocalDate fechaActual) {
        // Obtener el último día del mes actual
        LocalDate ultimoDiaDelMes = fechaActual.withDayOfMonth(fechaActual.lengthOfMonth());

        // Llamar al método del repositorio pasando ambos parámetros
        return loteRepository.findLotesProximosAVencer(fechaActual, ultimoDiaDelMes);
    }


    /*
    public void cambiarEstado(Long id) {
        loteRepository.findById(id).ifPresent(lote -> {
            lote.setEstado(!lote.getEstado());
            loteRepository.save(lote);

        });
    }
     */






}
