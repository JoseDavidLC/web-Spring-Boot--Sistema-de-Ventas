package com.pastasluciana.mvcjavaweb.system.service;

import com.pastasluciana.mvcjavaweb.system.Repository.PermisoRepository;
import com.pastasluciana.mvcjavaweb.system.model.Permiso;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PermisoService {

    @Autowired
    private PermisoRepository permisoRepository;

    public List<Permiso> obtenerTodosLosPermisos() {
        return permisoRepository.findAll();
    }
}
