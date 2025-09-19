package com.pastasluciana.mvcjavaweb.sale.model;

import com.pastasluciana.mvcjavaweb.sale.enums.EstadoAtencion;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "lead_requests")
@Getter
@Setter
public class LeadRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 80, nullable = false)
    private String nombre;

    @Column(length = 70, nullable = false)
    private String email;

    @Column(name = "n_celular", length = 15, nullable = false)
    private String numeroCelular;

    @Column(length = 255)
    private String mensaje;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_atencion", length = 50, nullable = false)
    private EstadoAtencion estadoAtencion;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private Empleado empleado; // Referencia al empleado que atendió

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNumeroCelular() {
        return numeroCelular;
    }

    public void setNumeroCelular(String numeroCelular) {
        this.numeroCelular = numeroCelular;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public EstadoAtencion getEstadoAtencion() {
        return estadoAtencion;
    }

    public void setEstadoAtencion(EstadoAtencion estadoAtencion) {
        this.estadoAtencion = estadoAtencion;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }
}

