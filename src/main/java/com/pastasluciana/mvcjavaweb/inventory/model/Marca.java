package com.pastasluciana.mvcjavaweb.inventory.model;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "marca")
public class Marca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "caracteristica_id")
    private Caracteristica caracteristica;

    // Getters and Setters


    public long getId() {
        return id;
    }

    public Caracteristica getCaracteristica() {
        return caracteristica;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setCaracteristica(Caracteristica caracteristica) {
        this.caracteristica = caracteristica;
    }

    @OneToMany(mappedBy = "marca")
    private List<Producto> productos;


}
