package com.banco.products;

/**
 * Producto abstracto: Prestamo.
 */
public interface Prestamo {

    /** Solicita el préstamo por el monto indicado y retorna un mensaje descriptivo. */
    String solicitarPrestamo(double monto);

    /** Retorna la tasa de interés efectiva anual (en porcentaje). */
    double getTasaInteres();

    /** Retorna el monto máximo aprobable para este tipo de préstamo. */
    double getMontoMaximo();

    /** Retorna el nombre comercial del tipo de préstamo. */
    String getTipoPrestamo();
}
