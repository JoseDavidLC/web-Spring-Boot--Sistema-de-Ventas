package com.pastasluciana.mvcjavaweb.inventory.dto;

import java.math.BigDecimal;
import java.util.List;

public class SuministroDTO {

    private Long proveedorId;
    private String tipo_suministro;
    private BigDecimal total;

    private List<DetalleProductoDTO> producto;

    // Getters y setters

    public Long getProveedorId() {
        return proveedorId;
    }

    public void setProveedorId(Long proveedorId) {
        this.proveedorId = proveedorId;
    }

    public String getTipo_suministro() {
        return tipo_suministro;
    }
    public void setTipo_suministro(String tipo_suministro) {
        this.tipo_suministro = tipo_suministro;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<DetalleProductoDTO> getProducto() {
        return producto;
    }

    public void setProducto(List<DetalleProductoDTO> producto) {
        this.producto = producto;
    }

    public  static class DetalleProductoDTO{
        private Long productoId;
        private Long loteId;
        private int cantidad;
        private BigDecimal  precioUnitario;

        public Long getProductoId() {
            return productoId;
        }

        public void setProductoId(Long productoId) {
            this.productoId = productoId;
        }

        public Long getLoteId() {
            return loteId;
        }

        public void setLoteId(Long loteId) {
            this.loteId = loteId;
        }

        public int getCantidad() {
            return cantidad;
        }

        public void setCantidad(int cantidad) {
            this.cantidad = cantidad;
        }

        public BigDecimal getPrecioUnitario() {
            return precioUnitario;
        }

        public void setPrecioUnitario(BigDecimal precioUnitario) {
            this.precioUnitario = precioUnitario;
        }
    }
}
