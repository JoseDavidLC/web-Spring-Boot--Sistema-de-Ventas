package com.pastasluciana.mvcjavaweb.inventory.service;

import com.pastasluciana.mvcjavaweb.inventory.model.Categoria;
import com.pastasluciana.mvcjavaweb.inventory.model.Caracteristica;
import com.pastasluciana.mvcjavaweb.inventory.repository.CategoriaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private CaracteristicaService caracteristicaService;

    public List<Categoria> findAll() {
        return categoriaRepository.findAll();
    }

    public  List<Categoria> optenerCategoriasActivas() {
        return categoriaRepository.findByCaracteristica_EstadoTrue();
    }


    public List<Categoria> obtenerCategoriasParaProductosVenta() {
        return categoriaRepository.findDistinctByTipoProductoAndEstado("Venta", true);
    }

    public List<Categoria> obtenerCategoriasParaProductosInsumo() {
        return categoriaRepository.findDistinctByTipoProductoAndEstado("Insumo", true);
    }

    public Optional<Categoria> findById(Long id) {
        return categoriaRepository.findById(id);
    }

    public Categoria save(Caracteristica caracteristica) {
        Caracteristica savedCaracteristica = caracteristicaService.save(caracteristica);
        Categoria categoria = new Categoria();
        categoria.setCaracteristica(savedCaracteristica);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria updateCategoria(Long categoriaId, Caracteristica nuevaCaracteristica) {
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + categoriaId));

        Caracteristica caracteristicaActualizada = caracteristicaService.actualizarCaracteristica(
                categoria.getCaracteristica().getId(), nuevaCaracteristica);
        categoria.setCaracteristica(caracteristicaActualizada);

        return categoriaRepository.save(categoria);
    }

    public void deleteById(Long id) {
        categoriaRepository.deleteById(id);
    }

    @Transactional
    public void cambiarEstado(Long categoriaId) {
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        caracteristicaService.cambiarEstado(categoria.getCaracteristica().getId());
    }
}
