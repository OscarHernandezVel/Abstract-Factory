package com.banco.products;

/**
 * Producto abstracto: Tarjeta.
 */
public interface Tarjeta {

    /** Emite la tarjeta y retorna un mensaje descriptivo de la operación. */
    String emitirTarjeta();

    /** Retorna el límite de crédito asignado (0 si es una tarjeta débito). */
    double getLimiteCredito();

    /** Retorna el nombre comercial del tipo de tarjeta. */
    String getTipoTarjeta();
}
