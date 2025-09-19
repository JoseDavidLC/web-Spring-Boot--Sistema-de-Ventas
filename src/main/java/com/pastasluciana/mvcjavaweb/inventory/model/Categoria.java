package com.pastasluciana.mvcjavaweb.inventory.model;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "caracteristica_id")
    private Caracteristica caracteristica;

    @OneToMany(mappedBy = "categoria")
    private List<Producto> productos;

    // Getters and Setters


    public Long getId() {
        return id;
    }

    public Caracteristica getCaracteristica() {
        return caracteristica;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCaracteristica(Caracteristica caracteristica) {
        this.caracteristica = caracteristica;
    }
}
