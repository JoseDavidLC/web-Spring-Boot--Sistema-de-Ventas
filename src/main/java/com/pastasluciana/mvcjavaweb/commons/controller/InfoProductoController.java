package com.pastasluciana.mvcjavaweb.commons.controller;

import com.pastasluciana.mvcjavaweb.inventory.repository.LoteRepository;
import com.pastasluciana.mvcjavaweb.inventory.repository.ProductoRepository;
import com.pastasluciana.mvcjavaweb.inventory.service.ProductoService;
import com.pastasluciana.mvcjavaweb.inventory.model.Lote;
import com.pastasluciana.mvcjavaweb.inventory.model.Producto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/info-producto") // Ruta base para mantener organizado
public class InfoProductoController {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private ProductoService productoService;

    /*
    // Obtener lotes de un producto
    @GetMapping("/lotes/{productoId}")
    @ResponseBody
    public List<Lote> obtenerLotesPorProducto(@PathVariable Long productoId) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        //return loteRepository.findByProducto(producto);
        return  loteRepository.findByProductoAndEstadoTrue(producto);
    }
     */
    @GetMapping("/lotes/{productoId}")
    @ResponseBody
    public List<Map<String, Object>> obtenerLotesPorProducto(@PathVariable Long productoId) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

        List<Lote> lotes = loteRepository.findByProductoAndEstadoTrue(producto);

        return lotes.stream().map(l -> {
            Map<String, Object> loteInfo = new HashMap<>();
            loteInfo.put("id", l.getId());
            loteInfo.put("nombre", l.getNombre());
            //loteInfo.put("fechaVencimiento", l.getFechaVencimiento()); // asumiendo que es LocalDate [2025,5,30]
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // "2025-05-30".
            loteInfo.put("fechaVencimiento", l.getFechaVencimiento().format(formatter));
            loteInfo.put("stockLote", l.getStockLote());
            return loteInfo;
        }).toList();
    }

    @GetMapping("/productos/{id}/info-producto")
    @ResponseBody
    public Map<String, Object> obtenerInfoProducto(@PathVariable Long id) {
        Producto producto = productoService.buscarPorId(id);

        Map<String, Object> productoInfo = new HashMap<>();
        productoInfo.put("id", producto.getId());
        productoInfo.put("nombre", producto.getNombre());
        productoInfo.put("imagenPath", producto.getImagenPath());
        productoInfo.put("precioCompra", producto.getPrecioCompra());
        productoInfo.put("precioVenta", producto.getPrecioVenta());
        productoInfo.put("stockTotal", producto.getStockTotal());
        productoInfo.put("presentacion", producto.getPresentacion().getCaracteristica().getNombre());
        productoInfo.put("marca", producto.getMarca().getCaracteristica().getNombre());
        productoInfo.put("categoria", producto.getCategoria().getCaracteristica().getNombre());
        productoInfo.put("estadoStock", producto.getEstadoStock());

        return productoInfo;
    }

    // Obtener imagen del producto
    @GetMapping("/productos/{id}/imagen-path")
    @ResponseBody
    public String obtenerImagen(@PathVariable Long id) {
        return productoService.buscarPorId(id).getImagenPath();
    }

    // Obtener informacion del producto para crud ventas
    @GetMapping("/productos/{id}/precio-venta")
    @ResponseBody
    public BigDecimal obtenerPrecioVenta(@PathVariable Long id) {
        return productoService.buscarPorId(id).getPrecioVenta();
    }



    // Obtener precio de compra del producto para crud suministro
    @GetMapping("/productos/{id}/precio-compra")
    public BigDecimal obtenerPrecioCompra(@PathVariable Long id) {
        return productoService.buscarPorId(id).getPrecioCompra();
    }
}
