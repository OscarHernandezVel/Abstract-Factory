package com.banco.factories;

import com.banco.products.Cuenta;
import com.banco.products.EmpresaProducts;
import com.banco.products.Prestamo;
import com.banco.products.Seguro;
import com.banco.products.Tarjeta;

/** Fábrica concreta: produce la familia completa de productos EMPRESA. */
public class FabricaEmpresa implements FabricaProductosBancarios {

    @Override
    public Cuenta crearCuenta() {
        return new EmpresaProducts.CuentaEmpresarial();
    }

    @Override
    public Tarjeta crearTarjeta() {
        return new EmpresaProducts.TarjetaEmpresarial();
    }

    @Override
    public Prestamo crearPrestamo() {
        return new EmpresaProducts.PrestamoEmpresarial();
    }

    @Override
    public Seguro crearSeguro() {
        return new EmpresaProducts.SeguroEmpresarial();
    }

    @Override
    public String getTipoCliente() {
        return "EMPRESA";
    }
}
