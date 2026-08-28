package com.banco.products;

/**
 * Producto abstracto: Cuenta.
 * Cada familia (Personal, Empresa, Premium) provee su propia
 * implementación concreta y compatible con el resto de productos
 * de su misma familia.
 */
public interface Cuenta {

    /** Abre la cuenta y retorna un mensaje descriptivo de la operación. */
    String abrirCuenta();

    /** Retorna el saldo actual disponible en la cuenta. */
    double consultarSaldo();

    /** Retorna el nombre comercial del tipo de cuenta (ej. "Cuenta Ahorros Personal"). */
    String getTipoCuenta();

    /** Retorna la tasa de interés anual asociada a la cuenta (en porcentaje). */
    double getTasaInteres();
}
