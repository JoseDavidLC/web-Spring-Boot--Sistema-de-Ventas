package com.pastasluciana.mvcjavaweb.commons.service;

import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import com.pastasluciana.mvcjavaweb.commons.repository.DatosPersonaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DatosPersonaService {

    @Autowired
    private DatosPersonaRepository datosPersonaRepository;

    public List<DatosPersona> findAll() {
        return datosPersonaRepository.findAll();
    }

    public Optional<DatosPersona> findById(Long id) {
        return datosPersonaRepository.findById(id);
    }

    public DatosPersona save(DatosPersona datosPersona) {
        return datosPersonaRepository.save(datosPersona);
    }

    public DatosPersona actualizarDatosPersona(Long datosPersonaId, DatosPersona nuevosDatos) {
        DatosPersona datosExistente = datosPersonaRepository.findById(datosPersonaId)
                .orElseThrow(() -> new RuntimeException("DatosPersonales no encontrados con ID: " + datosPersonaId));

        datosExistente.setRazonSocial(nuevosDatos.getRazonSocial());
        datosExistente.setDireccion(nuevosDatos.getDireccion());
        datosExistente.setNumeroCelular(nuevosDatos.getNumeroCelular());
        datosExistente.setTipoPersona(nuevosDatos.getTipoPersona());
        datosExistente.setNumeroDocumento(nuevosDatos.getNumeroDocumento());
        datosExistente.setTipoDocumento(nuevosDatos.getTipoDocumento());
        datosExistente.setDepartamento(nuevosDatos.getDepartamento());
        datosExistente.setCiudad(nuevosDatos.getCiudad());
        // 💡 Asegurar que también se actualiza
        datosExistente.setEstado(nuevosDatos.getEstado());
        datosExistente.setEmail(nuevosDatos.getEmail());

        return datosPersonaRepository.save(datosExistente);
    }


    public void deleteById(Long id) {
        datosPersonaRepository.deleteById(id);
    }

    @Transactional
    public void cambiarEstado(Long id) {
        DatosPersona datos = datosPersonaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("DatosPersonales no encontrados con ID: " + id));

        datos.setEstado(!datos.getEstado()); // Invierte el estado
        datosPersonaRepository.save(datos);
    }


    private void validarDatosUnicos(DatosPersona datos) {
        if (datosPersonaRepository.findByEmail(datos.getEmail()).isPresent()) {
            throw new IllegalArgumentException("El correo electrónico ya está en uso.");
        }
        if (datos.getNumeroCelular() != null &&
                datosPersonaRepository.findByNumeroCelular(datos.getNumeroCelular()).isPresent()) {
            throw new IllegalArgumentException("El número de celular ya está en uso.");
        }
        if (datos.getNumeroDocumento() != null &&
                datosPersonaRepository.findByNumeroDocumento(datos.getNumeroDocumento()).isPresent()) {
            throw new IllegalArgumentException("El número de documento ya está en uso.");
        }
    }

    private void validarDatosUnicosAlActualizar(Long id, DatosPersona datos) {
        if (datosPersonaRepository.existsByEmailAndIdNot(datos.getEmail(), id)) {
            throw new IllegalArgumentException("El correo electrónico ya está en uso por otro registro.");
        }
        if (datos.getNumeroCelular() != null &&
                datosPersonaRepository.existsByNumeroCelularAndIdNot(datos.getNumeroCelular(), id)) {
            throw new IllegalArgumentException("El número de celular ya está en uso por otro registro.");
        }
        if (datos.getNumeroDocumento() != null &&
                datosPersonaRepository.existsByNumeroDocumentoAndIdNot(datos.getNumeroDocumento(), id)) {
            throw new IllegalArgumentException("El número de documento ya está en uso por otro registro.");
        }
    }

}
