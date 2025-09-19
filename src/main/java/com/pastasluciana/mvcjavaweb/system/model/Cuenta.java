package com.pastasluciana.mvcjavaweb.system.model;

import jakarta.persistence.*;

@Entity
@Table(name = "cuenta")
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_user", nullable = false, length = 30)
    private String nombreUser;

    @Column(name = "email", nullable = false, length = 70, unique = true)
    private String email;

    @Column(name = "contraseña", nullable = false, length = 100)
    private String contraseña;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @Column(name = "imagen_path", length = 255)
    private String imagenPath;

    @ManyToOne
    @JoinColumn(name = "rol_id", referencedColumnName = "id", nullable = false)
    private Role rol;

    // Getters and Setters


    public Long getId() {
        return id;
    }

    public String getNombreUser() {
        return nombreUser;
    }

    public String getEmail() {
        return email;
    }

    public String getContraseña() {
        return contraseña;
    }

    public Integer getEstado() {
        return estado;
    }

    public String getImagenPath() {
        return imagenPath;
    }

    public Role getRol() {
        return rol;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNombreUser(String nombreUser) {
        this.nombreUser = nombreUser;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setContraseña(String contraseña) {
        this.contraseña = contraseña;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public void setImagenPath(String imagenPath) {
        this.imagenPath = imagenPath;
    }

    public void setRol(Role rol) {
        this.rol = rol;
    }
}
