package com.pastasluciana.mvcjavaweb.inventory.service;

import com.pastasluciana.mvcjavaweb.inventory.model.Categoria;
import com.pastasluciana.mvcjavaweb.inventory.model.Marca;
import com.pastasluciana.mvcjavaweb.inventory.model.Presentacion;
import com.pastasluciana.mvcjavaweb.inventory.model.Producto;
import com.pastasluciana.mvcjavaweb.inventory.repository.ProductoRepository;
import com.pastasluciana.mvcjavaweb.system.service.ImagenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ImagenService imagenService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private MarcaService marcaService;

    @Autowired
    private PresentacionService presentacionService;

    // Método para obtener todos los productos
    public List<Producto> obtenerTodosProductos() {
        return productoRepository.findAll();
    }

    //Metodo para obtener todos los productos actibos
    public  List<Producto> obtenerProductosActivos() {
        return productoRepository.findByEstadoTrue();
    }

    //Ontener productos Por Tipo

   // List<Producto> productosVentaActivos = productoRepository.findByEstadoTrueAndTipoProducto("Venta");

    public List<Producto> obtenerProductosVentaActivos() {
        return productoRepository.findByEstadoTrueAndTipoProducto("Venta");
    }
    public List<Producto> obtenerProductosInsumoActivos() {
        return productoRepository.findByEstadoTrueAndTipoProducto("Insumo");
    }

    // Método para obtener un producto por su ID
    public Optional<Producto> obtenerProductoPorId(Long id) {
        return productoRepository.findById(id);
    }

    // Para optener informacion del producto en un Endpoint
    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
    }


    // Método para obtener las categorías, marcas y presentaciones
    public List<Categoria> obtenerCategorias() {
        return categoriaService.findAll();
    }

    public List<Marca> obtenerMarcas() {
        return marcaService.findAll();
    }

    public List<Presentacion> obtenerPresentaciones() {
        return presentacionService.findAll();
    }

    // Método para guardar un producto, incluyendo la imagen
    public Producto guardarProducto(Producto producto, MultipartFile imagen) throws IOException {
        // Verificar si la imagen no es nula y no está vacía antes de guardarla
        if (imagen != null && !imagen.isEmpty()) {
            // Guardar la imagen y obtener la ruta donde se guardó
            String imagenPath = imagenService.guardarImagen("productos", imagen);
            // Establecer la ruta de la imagen en el producto
            producto.setImagenPath(imagenPath);
        } else {
            // Opcional: Asignar una imagen por defecto si no se sube ninguna
            producto.setImagenPath("imagenes/default.jpg");
        }

        // Calcular el estado del stock basado en el stock total
        producto.setEstadoStock(producto.getStockTotal() > 0);

        // Guardar el producto en la base de datos
        return productoRepository.save(producto);
    }

    // Método para actualizar un producto
    public Producto actualizarProducto(Producto producto, Long id, MultipartFile imagen) throws IOException {
        Optional<Producto> productoExistente = productoRepository.findById(id);

        if (productoExistente.isPresent()) {
            Producto productoActualizado = productoExistente.get();

            // Actualizar los campos del producto
            productoActualizado.setNombre(producto.getNombre());
            productoActualizado.setDescripcion(producto.getDescripcion());
            productoActualizado.setEstado(producto.getEstado());
            productoActualizado.setPrecioVenta(producto.getPrecioVenta());
            productoActualizado.setPrecioCompra(producto.getPrecioCompra());
            productoActualizado.setTipoProducto(producto.getTipoProducto());
            productoActualizado.setCategoria(producto.getCategoria());
            productoActualizado.setMarca(producto.getMarca());
            productoActualizado.setPresentacion(producto.getPresentacion());

            // Establecer el stock total (no editable desde el CRUD)
            //productoActualizado.setStockTotal(producto.getStockTotal());

            // Calcular el estado del stock basado en el stock total
            //productoActualizado.setEstadoStock(productoActualizado.getStockTotal() > 0);

            // Si se proporciona una nueva imagen, la guardamos
            if (imagen != null && !imagen.isEmpty()) {
                // Eliminar la imagen anterior si la hay
                imagenService.eliminarImagen("productos", productoActualizado.getImagenPath());

                // Guardar la nueva imagen y obtener la ruta
                String nuevaImagenPath = imagenService.guardarImagen("productos", imagen);
                productoActualizado.setImagenPath(nuevaImagenPath);
            }

            return productoRepository.save(productoActualizado);
        }

        return null;
    }


    public boolean eliminarProducto(Long id) {
        Optional<Producto> productoExistente = productoRepository.findById(id);

        if (productoExistente.isPresent()) {
            Producto producto = productoExistente.get();

            try {
                // Eliminar la imagen asociada
                boolean imagenEliminada = imagenService.eliminarImagen("productos", producto.getImagenPath());

                // Eliminar el producto de la base de datos
                productoRepository.delete(producto);

                return imagenEliminada; // Retornar si la imagen se eliminó correctamente
            } catch (IOException e) {
                // Manejar la excepción, por ejemplo, logueando el error o retornando un valor predeterminado
                System.err.println("Error al eliminar la imagen: " + e.getMessage());
                return false;  // Si ocurre un error, podemos retornar false
            }
        }

        return false;
    }


    // Método para cambiar el estado de un producto (activo/inactivo)
    public void cambiarEstado(Long id) {
        Optional<Producto> producto = productoRepository.findById(id);

        if (producto.isPresent()) {
            Producto productoExistente = producto.get();
            productoExistente.setEstado(!productoExistente.getEstado()); // Cambia el estado (activo/inactivo)
            productoRepository.save(productoExistente);
        }
    }

    // Método para actualizar el estado del stock según el stock total
    public void actualizarEstadoStock(Long id) {
        Optional<Producto> productoOpt = productoRepository.findById(id);

        if (productoOpt.isPresent()) {
            Producto producto = productoOpt.get();

            // Verificar la condición y actualizar el estado del stock
            boolean nuevoEstadoStock = producto.getStockTotal() >= 15;
            if (producto.getEstadoStock() != nuevoEstadoStock) { // Solo actualizar si cambia
                producto.setEstadoStock(nuevoEstadoStock);
                productoRepository.save(producto);
            }
        }
    }

        /*
    // Método para eliminar un producto, incluyendo la eliminación de la imagen asociada
    public boolean eliminarProducto(Long id) {
        Optional<Producto> productoExistente = productoRepository.findById(id);

        if (productoExistente.isPresent()) {
            Producto producto = productoExistente.get();

            // Eliminar la imagen asociada
            boolean imagenEliminada = imagenService.eliminarImagen("productos", producto.getImagenPath());

            // Eliminar el producto de la base de datos
            productoRepository.delete(producto);

            return imagenEliminada; // Retornar si la imagen se eliminó correctamente
        }

        return false;
    }
     */

    // metodpos  no probados
    /*
    // Método para actualizar un producto
    public Producto actualizarProducto(Producto producto, Long id, MultipartFile imagen) throws IOException {
        Optional<Producto> productoExistente = productoRepository.findById(id);

        if (productoExistente.isPresent()) {
            Producto productoActualizado = productoExistente.get();

            // Guardar la imagen anterior antes de sobreescribirla
            String imagenAnterior = productoActualizado.getImagenPath();

            // Actualizar los campos del producto
            productoActualizado.setNombre(producto.getNombre());
            productoActualizado.setDescripcion(producto.getDescripcion());
            productoActualizado.setEstado(producto.getEstado());
            productoActualizado.setPrecioVenta(producto.getPrecioVenta());
            productoActualizado.setPrecioCompra(producto.getPrecioCompra());
            productoActualizado.setTipoProducto(producto.getTipoProducto());
            productoActualizado.setCategoria(producto.getCategoria());
            productoActualizado.setMarca(producto.getMarca());
            productoActualizado.setPresentacion(producto.getPresentacion());
            productoActualizado.setStockTotal(producto.getStockTotal());
            productoActualizado.setEstadoStock(productoActualizado.getStockTotal() > 0);

            // Si se sube una nueva imagen, eliminamos la anterior
            if (imagen != null && !imagen.isEmpty()) {
                imagenService.eliminarImagen("productos", imagenAnterior);

                // Guardar la nueva imagen
                String nuevaImagenPath = imagenService.guardarImagen("productos", imagen);
                productoActualizado.setImagenPath(nuevaImagenPath);
            }

            return productoRepository.save(productoActualizado);
        }

        return null;
    }

        public boolean eliminarProducto(Long id) {
        Optional<Producto> productoExistente = productoRepository.findById(id);

        if (productoExistente.isPresent()) {
            Producto producto = productoExistente.get();

            try {
                // Eliminar la imagen asociada
                imagenService.eliminarImagen("productos", producto.getImagenPath());

                // Eliminar el producto de la base de datos
                productoRepository.delete(producto);

                return true; // Eliminación exitosa
            } catch (IOException e) {
                System.err.println("Error al eliminar la imagen: " + e.getMessage());
                return false; // Ocurrió un error
            }
        }

        return false; // No se encontró el producto
    }

     */
}
