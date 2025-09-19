package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.dto.LoteRequest;
import com.pastasluciana.mvcjavaweb.inventory.model.Lote;
import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import com.pastasluciana.mvcjavaweb.inventory.repository.ProductoRepository;
import com.pastasluciana.mvcjavaweb.inventory.service.LoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/crear-lote")
public class LoteOrdenController {

    @Autowired
    private LoteService loteService;

    @Autowired
    private ProductoRepository productoRepository;

    @PostMapping
    @PreAuthorize("hasAuthority('crear-lote')")
    public ResponseEntity<String> crearLote(@RequestBody LoteRequest loteRequest) {
        // Crear un nuevo lote
        Lote lote = new Lote();
        lote.setNombre(loteRequest.getNombreLote());
        lote.setFechaVencimiento(LocalDate.parse(loteRequest.getFechaVencimiento()));


        // Obtener el producto desde la base de datos y asignarlo al lote
        Producto producto = productoRepository.findById(loteRequest.getProductoId())
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        lote.setProducto(producto);

        // Crear el lote y guardarlo
        loteService.crearLote(lote);

        return ResponseEntity.ok("Lote creado con éxito");
    }
}
