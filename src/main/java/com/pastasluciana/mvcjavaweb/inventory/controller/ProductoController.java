package com.pastasluciana.mvcjavaweb.inventory.controller;

import com.pastasluciana.mvcjavaweb.inventory.model.Lote;
import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import com.pastasluciana.mvcjavaweb.inventory.repository.LoteRepository;
import com.pastasluciana.mvcjavaweb.inventory.repository.ProductoRepository;
import com.pastasluciana.mvcjavaweb.inventory.service.CategoriaService;
import com.pastasluciana.mvcjavaweb.inventory.service.MarcaService;
import com.pastasluciana.mvcjavaweb.inventory.service.PresentacionService;
import com.pastasluciana.mvcjavaweb.inventory.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private MarcaService marcaService;

    @Autowired
    private PresentacionService presentacionService;

    @Autowired
    private LoteRepository loteRepository;

    // Listar productos
    @GetMapping
    @PreAuthorize("hasAuthority('ver-producto')")
    public String listProductos(Model model) {
        model.addAttribute("productos", productoService.obtenerTodosProductos());
        model.addAttribute("title", "Productos");
        model.addAttribute("content", "Producto/main");
        return "layouts/main_dashboard";
    }

    // Mostrar detalles de un producto
    @GetMapping("/info-producto/{id}")
    @PreAuthorize("hasAuthority('ver-detalles-producto')")
    public String detalleProducto(@PathVariable Long id, Model model) {
        Optional<Producto> optionalProducto = productoService.obtenerProductoPorId(id);
        if (optionalProducto.isPresent()) {
            Producto producto = optionalProducto.get();
            model.addAttribute("producto", optionalProducto.get());
            model.addAttribute("lotes",producto.getLotes());
            model.addAttribute("movimientos",producto.getMovimientoInventarios());
            model.addAttribute("title", "Detalles del Producto");
            model.addAttribute("content", "Producto/detail");
            return "layouts/main_dashboard";
        }
        return "redirect:/productos";
    }


    // Mostrar formulario para crear un producto
    @GetMapping("/create")
    @PreAuthorize("hasAuthority('crear-producto')")
    public String createProductoForm(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("categorias", categoriaService.optenerCategoriasActivas());
        model.addAttribute("marcas", marcaService.obtenerMarcasActivas());
        model.addAttribute("presentaciones", presentacionService.obtenerPresentacionesActivas());
        model.addAttribute("title", "Crear Producto");
        model.addAttribute("content", "Producto/create");
        return "layouts/main_dashboard";
    }

    // Guardar un nuevo producto
    @PostMapping("/store")
    @PreAuthorize("hasAuthority('crear-producto')")
    public String storeProducto(@ModelAttribute Producto producto,
                                @RequestParam(value = "imagen", required = false) MultipartFile imagen,
                                Model model) {
        try {
            productoService.guardarProducto(producto, imagen);
        } catch (IOException e) {
            model.addAttribute("error", "Hubo un problema al guardar la imagen.");
            model.addAttribute("productos", productoService.obtenerTodosProductos());
            model.addAttribute("title", "Productos");
            model.addAttribute("content", "Producto/main");
            return "alerts/general_alert";
        }
        return "redirect:/productos";
    }

    // Mostrar formulario para editar un producto
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAuthority('editar-producto')")
    public String editProductoForm(@PathVariable Long id, Model model) {
        Optional<Producto> optionalProducto = productoService.obtenerProductoPorId(id);
        if (optionalProducto.isPresent()) {
            model.addAttribute("producto", optionalProducto.get());
            model.addAttribute("categorias", categoriaService.optenerCategoriasActivas());
            model.addAttribute("marcas", marcaService.obtenerMarcasActivas());
            model.addAttribute("presentaciones", presentacionService.obtenerPresentacionesActivas());
            model.addAttribute("title", "Editar Producto");
            model.addAttribute("content", "Producto/edit");
            return "layouts/main_dashboard";
        }
        return "redirect:/productos";
    }

    // Actualizar un producto
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('editar-producto')")
    public String updateProducto(@PathVariable Long id,
                                 @ModelAttribute Producto producto,
                                 @RequestParam(value = "imagen", required = false) MultipartFile imagen,
                                 Model model) {
        try {
            productoService.actualizarProducto(producto, id, imagen);
        } catch (IOException e) {
            model.addAttribute("error", "Hubo un problema al actualizar la imagen.");
            model.addAttribute("productos", productoService.obtenerTodosProductos());
            model.addAttribute("title", "Productos");
            model.addAttribute("content", "Producto/main");
            return "alerts/general_alert";
        }
        return "redirect:/productos";
    }

    // Eliminar un producto
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('eliminar-producto')")
    public String deleteProducto(@PathVariable Long id, Model model) {
        try {
            productoService.eliminarProducto(id);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Este producto no se puede eliminar porque tiene registros asociados.");
            model.addAttribute("productos", productoService.obtenerTodosProductos());
            model.addAttribute("title", "Productos");
            model.addAttribute("content", "Producto/main");
            return "alerts/general_alert";
        }
        return "redirect:/productos";
    }

    /*
            } catch (IOException e) {
            model.addAttribute("error", "Hubo un error al eliminar la imagen.");
            model.addAttribute("productos", productoService.obtenerTodosProductos());
            model.addAttribute("title", "Productos");
            model.addAttribute("content", "Producto/main");
            return "alerts/general_alert";
     */

    // Cambiar estado de la producto (activo/inactivo)
    @PostMapping("/toggle-status/{id}")
    @PreAuthorize("hasAuthority('estado-producto')")
    public String toggleProductoStatus(@PathVariable Long id) {
        productoService.cambiarEstado(id);
        return "redirect:/productos";
    }




}
