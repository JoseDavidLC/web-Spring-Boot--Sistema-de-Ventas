package com.pastasluciana.mvcjavaweb.commons.factory;

import com.pastasluciana.mvcjavaweb.commons.model.DatosPersona;
import com.pastasluciana.mvcjavaweb.inventory.model.Proveedor;
import com.pastasluciana.mvcjavaweb.sale.model.Cliente;

public class ClienteFactory implements DatosPersonaFactory {
    @Override
    public Cliente crearCliente(DatosPersona datosPersona) {
        Cliente cliente = new Cliente();
        cliente.setDatosPersona(datosPersona);
        return cliente;
    }

    @Override
    public Proveedor crearProveedor(DatosPersona datosPersona) {
        throw new UnsupportedOperationException("ClienteFactory no puede crear proveedores");
    }
}
