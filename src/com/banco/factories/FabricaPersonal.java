package com.banco.factories;

import com.banco.products.Cuenta;
import com.banco.products.Prestamo;
import com.banco.products.PersonalProducts;
import com.banco.products.Seguro;
import com.banco.products.Tarjeta;

/** Fábrica concreta: produce la familia completa de productos PERSONAL. */
public class FabricaPersonal implements FabricaProductosBancarios {

    @Override
    public Cuenta crearCuenta() {
        return new PersonalProducts.CuentaAhorros();
    }

    @Override
    public Tarjeta crearTarjeta() {
        return new PersonalProducts.TarjetaDebito();
    }

    @Override
    public Prestamo crearPrestamo() {
        return new PersonalProducts.PrestamoPersonal();
    }

    @Override
    public Seguro crearSeguro() {
        return new PersonalProducts.SeguroPersonal();
    }

    @Override
    public String getTipoCliente() {
        return "PERSONAL";
    }
}
