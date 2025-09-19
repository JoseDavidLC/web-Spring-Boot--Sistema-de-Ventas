package com.pastasluciana.mvcjavaweb.inventory.model;

import com.pastasluciana.mvcjavaweb.inventory.enums.EstadoSuministro;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orden_suministro")
@Getter
@Setter
public class Suministro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", length = 50, unique = true)
    private String codigo;

    @Column(name = "fecha_hora")
    private LocalDateTime fechaHora;

    @Column(name = "estado")
    private boolean estado = true;

    @Column(name = "total", precision = 10, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_suministro", nullable = false)
    private EstadoSuministro estadoSuministro;

    @Column(name = "tipo_suministro", length = 20) // Insumo O Venta
    private String  tipoSuministro;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private Empleado empleado;

    @ManyToOne
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    @OneToMany(mappedBy = "suministro", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SuministroProducto> productos = new ArrayList();

    /*
    @ManyToMany
    @JoinTable(
            name = "suministro_producto",
            joinColumns = @JoinColumn(name = "suministro_id"),
            inverseJoinColumns = @JoinColumn(name = "producto_id")
    )
    private List<Producto> productos = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "suministro_producto",
            joinColumns = @JoinColumn(name = "suministro_id"),
            inverseJoinColumns = @JoinColumn(name = "lote_id")
    )
    private List<Lote> lotes = new ArrayList<>();
     */

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public boolean getEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public EstadoSuministro getEstadoSuministro() {
        return estadoSuministro;
    }

    public void setEstadoSuministro(EstadoSuministro estadoSuministro) {
        this.estadoSuministro = estadoSuministro;
    }

    public String getTipoSuministro() {
        return tipoSuministro;
    }

    public void setTipoSuministro(String tipoSuministro) {
        this.tipoSuministro = tipoSuministro;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    public List<SuministroProducto> getProductos() {
        return productos;
    }

    public void setProductos(List<SuministroProducto> productos) {
        this.productos = productos;
    }
}
