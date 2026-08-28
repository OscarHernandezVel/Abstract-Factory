package com.banco.factories;

import com.banco.products.Cuenta;
import com.banco.products.Prestamo;
import com.banco.products.PremiumProducts;
import com.banco.products.Seguro;
import com.banco.products.Tarjeta;

/** Fábrica concreta: produce la familia completa de productos PREMIUM. */
public class FabricaPremium implements FabricaProductosBancarios {

    @Override
    public Cuenta crearCuenta() {
        return new PremiumProducts.CuentaPremium();
    }

    @Override
    public Tarjeta crearTarjeta() {
        return new PremiumProducts.TarjetaPremium();
    }

    @Override
    public Prestamo crearPrestamo() {
        return new PremiumProducts.PrestamoPremium();
    }

    @Override
    public Seguro crearSeguro() {
        return new PremiumProducts.SeguroPremium();
    }

    @Override
    public String getTipoCliente() {
        return "PREMIUM";
    }
}
