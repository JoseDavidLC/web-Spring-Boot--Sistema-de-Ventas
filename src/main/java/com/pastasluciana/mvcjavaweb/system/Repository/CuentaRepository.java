package com.pastasluciana.mvcjavaweb.system.Repository;

import com.pastasluciana.mvcjavaweb.system.model.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByNombreUserAndIdNot(String nombreUser, Long id);

    //Optional<Cuenta> findByEmail(String email);

    // Método para encontrar cuenta por nombre de usuario
    Optional<Cuenta> findByNombreUser(String nombreUser);


    // asi es como el logion accede a email de la cuenta
    @Query("SELECT c FROM Cuenta c " +
            "JOIN FETCH c.rol r " +
            "LEFT JOIN FETCH r.permisos " +
            "WHERE c.email = :email")
    Optional<Cuenta> findByEmail(@Param("email") String email);

}
