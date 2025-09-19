package com.pastasluciana.mvcjavaweb.inventory.model;

import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "proveedores")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "datos_id", nullable = false, unique = true)
    private DatosPersona datosPersona;



    public Long getId() {
        return id;
    }

    public DatosPersona getDatosPersona() {
        return datosPersona;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setDatosPersona(DatosPersona datosPersona) {
        this.datosPersona = datosPersona;
    }
}
