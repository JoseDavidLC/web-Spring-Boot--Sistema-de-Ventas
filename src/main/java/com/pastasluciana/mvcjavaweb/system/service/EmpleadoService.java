package com.pastasluciana.mvcjavaweb.system.service;

import com.pastasluciana.mvcjavaweb.system.Repository.EmpleadoRepository;
import com.pastasluciana.mvcjavaweb.system.model.Empleado;
import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class EmpleadoService {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private CuentaService cuentaService;

    @Autowired
    private ImagenService imagenService;


    public List<Empleado> findAll() {
        return empleadoRepository.findAll();
    }

    public Optional<Empleado> findById(Long id) {
        return empleadoRepository.findById(id);
    }

    public Optional<Empleado> findByCuentaId(Long cuentaId) {
        return empleadoRepository.findByCuentaId(cuentaId);
    }


    public Empleado save(Empleado empleado) {
        Cuenta cuentaGuardada = cuentaService.save(empleado.getCuenta());
        empleado.setCuenta(cuentaGuardada);
        return empleadoRepository.save(empleado);
    }


    @Transactional
    public Empleado updateEmpleado(Long empleadoId, Empleado nuevoEmpleado) {
        Empleado empleadoExistente = empleadoRepository.findById(empleadoId)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + empleadoId));

        Cuenta cuentaActualizada = cuentaService.updateCuenta(
                empleadoExistente.getCuenta().getId(),
                nuevoEmpleado.getCuenta()
        );

        empleadoExistente.setCuenta(cuentaActualizada);
        return empleadoRepository.save(empleadoExistente);
    }


    public void deleteById(Long id) {
        empleadoRepository.deleteById(id);
    }

    @Transactional
    public void cambiarEstado(Long empleadoId) {
        Empleado empleado = empleadoRepository.findById(empleadoId)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

        cuentaService.cambiarEstado(empleado.getCuenta().getId());
    }
}
