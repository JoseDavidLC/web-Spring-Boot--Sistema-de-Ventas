package com.pastasluciana.mvcjavaweb.commons.factory;

import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import com.pastasluciana.mvcjavaweb.inventory.model.Proveedor;
import com.pastasluciana.mvcjavaweb.sale.model.Cliente;

public class ProveedorFactory implements DatosPersonaFactory {
    @Override
    public Proveedor crearProveedor(DatosPersona datosPersona) {
        Proveedor proveedor = new Proveedor();
        proveedor.setDatosPersona(datosPersona);
        return proveedor;
    }

    @Override
    public Cliente crearCliente(DatosPersona datosPersona) {
        throw new UnsupportedOperationException("ProveedorFactory no puede crear clientes");
    }
}
