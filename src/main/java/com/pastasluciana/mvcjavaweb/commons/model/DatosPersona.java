package com.pastasluciana.mvcjavaweb.commons.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "datos_personales")
public class DatosPersona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "razon_social", nullable = false, length = 80)
    private String razonSocial;

    @Column(name = "email", nullable = false, length = 70, unique = true)
    private String email;

    @Column(name = "direccion", nullable = false, length = 80)
    private String direccion;

    @Column(name = "n_celular", length = 20, unique = true)
    private String numeroCelular;

    @Column(name = "tipo_persona", nullable = false, length = 20)
    private String tipoPersona;

    @Column(nullable = false)
    private Boolean estado = true;

    @Column(name = "num_documento", length = 20, unique = true)
    private String numeroDocumento;

    @Column(name = "tipo_documento", nullable = false, length = 10)
    private String tipoDocumento;

    @Column(length = 50)
    private String departamento;

    @Column(length = 30)
    private String ciudad;


    public Long getId() {
        return id;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public String getEmail() {
        return email;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getNumeroCelular() {
        return numeroCelular;
    }

    public String getTipoPersona() {
        return tipoPersona;
    }

    public Boolean getEstado() {
        return estado;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public String getDepartamento() {
        return departamento;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setNumeroCelular(String numeroCelular) {
        this.numeroCelular = numeroCelular;
    }

    public void setTipoPersona(String tipoPersona) {
        this.tipoPersona = tipoPersona;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }
}
