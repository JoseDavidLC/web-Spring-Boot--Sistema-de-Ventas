package com.pastasluciana.mvcjavaweb.inventory.service;

import com.pastasluciana.mvcjavaweb.inventory.model.Caracteristica;
import com.pastasluciana.mvcjavaweb.inventory.repository.CaracteristicaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CaracteristicaService {

    @Autowired
    private CaracteristicaRepository repository;

    public List<Caracteristica> findAll() {
        return repository.findAll();
    }

    public Optional<Caracteristica> findById(Long id) {
        return repository.findById(id);
    }

    public Caracteristica save(Caracteristica caracteristica) {
        return repository.save(caracteristica);
    }

    public Caracteristica actualizarCaracteristica(Long caracteristicaId, Caracteristica nuevaCaracteristica) {
        Caracteristica caracteristicaExistente = repository.findById(caracteristicaId)
                .orElseThrow(() -> new RuntimeException("Característica no encontrada con ID: " + caracteristicaId));

        caracteristicaExistente.setNombre(nuevaCaracteristica.getNombre());
        caracteristicaExistente.setDescripcion(nuevaCaracteristica.getDescripcion());
        caracteristicaExistente.setEstado(nuevaCaracteristica.getEstado());

        return repository.save(caracteristicaExistente);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    public void cambiarEstado(Long id) {
        Caracteristica caracteristica = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Característica no encontrada con ID: " + id));

        caracteristica.setEstado(!caracteristica.getEstado()); // Invierte el estado
        repository.save(caracteristica);
    }
}
