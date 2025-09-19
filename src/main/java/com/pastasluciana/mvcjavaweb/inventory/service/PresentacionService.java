package com.pastasluciana.mvcjavaweb.inventory.service;

import com.pastasluciana.mvcjavaweb.inventory.model.Presentacion;
import com.pastasluciana.mvcjavaweb.inventory.model.Caracteristica;
import com.pastasluciana.mvcjavaweb.inventory.repository.PresentacionRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PresentacionService {

    @Autowired
    private PresentacionRepository presentacionRepository;

    @Autowired
    private CaracteristicaService caracteristicaService;

    public List<Presentacion> findAll() {
        return presentacionRepository.findAll();
    }

    public  List<Presentacion> obtenerPresentacionesActivas() {
        return presentacionRepository.findByCaracteristica_EstadoTrue();
    }

    /*
    public List<Presentacion> obtenerPresentacionesParaProductosVenta() {
        return presentacionRepository.findDistinctByProductos_TipoProductoAndProductos_Estado("Venta", true);
    }
     */


    public List<Presentacion> obtenerPresentacionesParaProductosVenta() {
        return presentacionRepository.findDistinctByTipoProductoAndEstado("Venta", true);
    }

    public List<Presentacion> obtenerPresentacionesParaProductosInsumo() {
        return presentacionRepository.findDistinctByTipoProductoAndEstado("Insumo", true);
    }

    public Optional<Presentacion> findById(Long id) {
        return presentacionRepository.findById(id);
    }

    public Presentacion save(Caracteristica caracteristica) {
        Caracteristica savedCaracteristica = caracteristicaService.save(caracteristica);
        Presentacion presentacion = new Presentacion();
        presentacion.setCaracteristica(savedCaracteristica);
        return presentacionRepository.save(presentacion);
    }

    @Transactional
    public Presentacion updatePresentacion(Long presentacionId, Caracteristica nuevaCaracteristica) {
        Presentacion presentacion = presentacionRepository.findById(presentacionId)
                .orElseThrow(() -> new RuntimeException("Presentación no encontrada con ID: " + presentacionId));

        Caracteristica caracteristicaActualizada = caracteristicaService.actualizarCaracteristica(
                presentacion.getCaracteristica().getId(), nuevaCaracteristica);
        presentacion.setCaracteristica(caracteristicaActualizada);

        return presentacionRepository.save(presentacion);
    }

    public void deleteById(Long id) {
        presentacionRepository.deleteById(id);
    }

    @Transactional
    public void cambiarEstado(Long presentacionId) {
        Presentacion presentacion = presentacionRepository.findById(presentacionId)
                .orElseThrow(() -> new RuntimeException("Presentación no encontrada"));

        caracteristicaService.cambiarEstado(presentacion.getCaracteristica().getId());
    }
}

