package com.banco.products;

/**
 * Producto abstracto: Seguro.
 */
public interface Seguro {

    /** Contrata el seguro y retorna un mensaje descriptivo de la operación. */
    String contratarSeguro();

    /** Retorna una descripción de la cobertura ofrecida. */
    String getCobertura();

    /** Retorna el valor de la prima mensual. */
    double getPrimaMensual();

    /** Retorna el nombre comercial del tipo de seguro. */
    String getTipoSeguro();
}
