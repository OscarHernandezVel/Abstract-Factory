package com.banco.factories;

import com.banco.products.Cuenta;
import com.banco.products.Prestamo;
import com.banco.products.Seguro;
import com.banco.products.Tarjeta;

/**
 * Abstract Factory.
 *
 * Declara el contrato para crear una FAMILIA completa de productos
 * bancarios relacionados (Cuenta, Tarjeta, Prestamo, Seguro) sin
 * acoplar el código cliente a las clases concretas.
 *
 * Punto clave del patrón (compatibilidad de familia):
 * cada implementación concreta (FabricaPersonal, FabricaEmpresa,
 * FabricaPremium) garantiza que los 4 productos que entrega
 * pertenecen siempre a la MISMA familia. Así se evita, por diseño,
 * mezclar por error una CuentaPremium con una TarjetaDebito Personal:
 * el cliente del patrón solo conoce esta interfaz y nunca instancia
 * productos concretos directamente.
 */
public interface FabricaProductosBancarios {

    Cuenta crearCuenta();

    Tarjeta crearTarjeta();

    Prestamo crearPrestamo();

    Seguro crearSeguro();

    /** Identificador legible de la familia/tipo de cliente que representa esta fábrica. */
    String getTipoCliente();
}
