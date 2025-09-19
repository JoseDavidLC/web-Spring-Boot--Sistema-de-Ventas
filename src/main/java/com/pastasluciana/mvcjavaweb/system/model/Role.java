package com.pastasluciana.mvcjavaweb.system.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nombre;

    @ManyToMany
    @JoinTable(
            name = "rol_permisos",
            joinColumns = @JoinColumn(name = "id_rol"),
            inverseJoinColumns = @JoinColumn(name = "id_permiso")
    )
    private Set<Permiso> permisos = new HashSet<>();


    @OneToMany(mappedBy = "rol")
    private List<Cuenta> cuentas;

    public Role() {}

    public Role(String nombre) {
        this.nombre = nombre;
    }



    // ✅ Método getPermisos con tipo de retorno correcto
    public Set<Permiso> getPermisos() {
        return permisos;
    }

    // ✅ Método setPermisos con parámetro correcto
    public void setPermisos(Set<Permiso> permisos) {
        this.permisos = permisos;
    }

    // ✅ Getters y Setters adicionales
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

    public List<Cuenta> getCuentas() {
        return cuentas;
    }

    public void setCuentas(List<Cuenta> cuentas) {
        this.cuentas = cuentas;
    }
}
