package com.pastasluciana.mvcjavaweb.system.service;

import com.pastasluciana.mvcjavaweb.system.Repository.RoleRepository;
import com.pastasluciana.mvcjavaweb.system.Repository.PermisoRepository;
import com.pastasluciana.mvcjavaweb.system.model.Role;
import com.pastasluciana.mvcjavaweb.system.model.Permiso;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RoleService {

    @Autowired
    private RoleRepository rolRepository;

    @Autowired
    private PermisoRepository permisoRepository;

    // Obtener todos los roles
    public List<Role> findAllRoles() {
        return rolRepository.findAll();
    }

    // Buscar un rol por ID
    public Optional<Role> findRoleById(Long id) {
        return rolRepository.findById(id);
    }

    // Crear un nuevo rol
    @Transactional
    public Role createRole(String nombre, List<Long> permisosIds) {
        Role role = new Role(nombre);
        Set<Permiso> permisos = permisosIds.stream()
                .map(permisoRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());
        role.setPermisos(permisos);
        return rolRepository.save(role);
    }

    // Actualizar un rol
    @Transactional
    public Role updateRole(Long id, String nombre, List<Long> permisosIds) {
        Optional<Role> optionalRole = rolRepository.findById(id);
        if (optionalRole.isPresent()) {
            Role role = optionalRole.get();
            role.setNombre(nombre);
            Set<Permiso> permisos = permisosIds.stream()
                    .map(permisoRepository::findById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toSet());
            role.setPermisos(permisos);
            return rolRepository.save(role);
        }
        return null;
    }

    // Eliminar un rol
    @Transactional
    public void deleteRole(Long id) {
        rolRepository.deleteById(id);
    }
}
