package com.pastasluciana.mvcjavaweb.inventory.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @Column(name = "nombre", nullable = false, length = 60)
    private String nombre;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @Column(name = "estado", nullable = false)
    private boolean estado = true;

    @Column(name = "stock_total", nullable = false)
    private int stockTotal;

    @Column(name = "estado_stock", nullable = false)
    private boolean estadoStock = true;

    @Column(name = "imagen_path", length = 255)
    private String imagenPath; // aca se guarda la ruta de la imagen

    @Column(name = "precio_venta", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioVenta;

    @Column(name = "precio_compra", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioCompra;

    @Column(name = "tipo_producto", length = 50)  // Venta - Insumo
    private String tipoProducto; // en el formulario ya se define con un select el tipo de producto

    // caracteristicas: categogia,marca,presenrtacion
    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "marca_id")
    private Marca marca;

    @ManyToOne
    @JoinColumn(name = "presentacion_id")
    private Presentacion presentacion;

    // relacion bidirecional para saber que lotes tiene ese producto
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Lote> lotes = new ArrayList<>();

    @OneToMany(mappedBy = "producto",cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private  List<MovimientoInventario> movimientoInventarios = new ArrayList<>();


    //relacion bidirecional
    /*
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Lote> lotes = new ArrayList<>();
     */


    /*
    @ManyToMany(mappedBy = "productos")
    private List<OrdenSuministro> ordenes = new ArrayList<>();
     */



    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean getEstado() {
        return estado;
    }

    public int getStockTotal() {
        return stockTotal;
    }

    public boolean getEstadoStock() {
        return estadoStock;
    }

    public String getImagenPath() {
        return imagenPath;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public BigDecimal getPrecioCompra() {
        return precioCompra;
    }

    public String getTipoProducto() {
        return tipoProducto;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Marca getMarca() {
        return marca;
    }

    public Presentacion getPresentacion() {
        return presentacion;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setStockTotal(int stockTotal) {
        this.stockTotal = stockTotal;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public void setEstadoStock(boolean estadoStock) {
        this.estadoStock = estadoStock;
    }

    public void setImagenPath(String imagenPath) {
        this.imagenPath = imagenPath;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public void setPrecioCompra(BigDecimal precioCompra) {
        this.precioCompra = precioCompra;
    }

    public void setTipoProducto(String tipoProducto) {
        this.tipoProducto = tipoProducto;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public void setPresentacion(Presentacion presentacion) {
        this.presentacion = presentacion;
    }

    public List<Lote> getLotes() {
        return lotes;
    }

    public void setLotes(List<Lote> lotes) {
        this.lotes = lotes;
    }

    public List<MovimientoInventario> getMovimientoInventarios() {
        return movimientoInventarios;
    }

    public void setMovimientoInventarios(List<MovimientoInventario> movimientoInventarios) {
        this.movimientoInventarios = movimientoInventarios;
    }
}