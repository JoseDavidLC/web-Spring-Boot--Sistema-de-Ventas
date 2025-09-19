package com.pastasluciana.mvcjavaweb.inventory.service;

import com.pastasluciana.mvcjavaweb.inventory.model.Marca;
import com.pastasluciana.mvcjavaweb.inventory.model.Caracteristica;
import com.pastasluciana.mvcjavaweb.inventory.repository.MarcaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MarcaService {

    @Autowired
    private MarcaRepository marcaRepository;

    @Autowired
    private CaracteristicaService caracteristicaService;

    public List<Marca> findAll() {
        return marcaRepository.findAll();
    }

    public  List<Marca> obtenerMarcasActivas(){
        return  marcaRepository.findByCaracteristica_EstadoTrue();
    }

    public List<Marca> obtenerMarcasParaProductosVenta() {
        return marcaRepository.findDistinctByTipoProductoAndEstado("Venta", true);
    }

    public List<Marca> obtenerMarcasParaProductosInsumo() {
        return marcaRepository.findDistinctByTipoProductoAndEstado("Insumo", true);
    }

    public Optional<Marca> findById(Long id) {
        return marcaRepository.findById(id);
    }

    public Marca save(Caracteristica caracteristica) {
        Caracteristica savedCaracteristica = caracteristicaService.save(caracteristica);
        Marca marca = new Marca();
        marca.setCaracteristica(savedCaracteristica);
        return marcaRepository.save(marca);
    }

    @Transactional
    public Marca updateMarca(Long marcaId, Caracteristica nuevaCaracteristica) {
        Marca marca = marcaRepository.findById(marcaId)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada con ID: " + marcaId));

        Caracteristica caracteristicaActualizada = caracteristicaService.actualizarCaracteristica(
                marca.getCaracteristica().getId(), nuevaCaracteristica);
        marca.setCaracteristica(caracteristicaActualizada);

        return marcaRepository.save(marca);
    }

    public void deleteById(Long id) {
        marcaRepository.deleteById(id);
    }

    @Transactional
    public void cambiarEstado(Long marcaId) {
        Marca marca = marcaRepository.findById(marcaId)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));

        caracteristicaService.cambiarEstado(marca.getCaracteristica().getId());
    }
}