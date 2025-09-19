package com.pastasluciana.mvcjavaweb.system.Repository;

import com.pastasluciana.mvcjavaweb.system.model.Cuenta;

public interface AuthenticationFacade {
    Cuenta getCurrentUser();
}
