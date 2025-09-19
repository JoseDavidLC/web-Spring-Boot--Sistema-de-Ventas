package com.pastasluciana.mvcjavaweb.inventory.dto;

import java.math.BigDecimal;
import java.util.List;

public class InsumoDTO {
    private BigDecimal total;

    private List<DetalleProductoDTO> producto;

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
