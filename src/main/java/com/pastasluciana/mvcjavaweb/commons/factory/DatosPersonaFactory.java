package com.pastasluciana.mvcjavaweb.commons.factory;

import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import com.pastasluciana.mvcjavaweb.inventory.model.Proveedor;
import com.pastasluciana.mvcjavaweb.sale.model.Cliente;

public interface DatosPersonaFactory {
    Cliente crearCliente(DatosPersona datosPersona);
    Proveedor crearProveedor(DatosPersona datosPersona);
}
