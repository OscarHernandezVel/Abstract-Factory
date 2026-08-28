package com.banco.products;

/**
 * Familia de productos concretos: PERSONAL.
 * Todas las clases anidadas aquí son mutuamente compatibles: fueron
 * diseñadas para trabajar juntas dentro del mismo perfil de cliente.
 */
public final class PersonalProducts {

    private PersonalProducts() {
        // Clase contenedora, no instanciable.
    }

    public static class CuentaAhorros implements Cuenta {
        private final double saldoInicial = 500_000.0;

        @Override
        public String abrirCuenta() {
            return "Cuenta de Ahorros Personal abierta con saldo inicial de $" + String.format("%,.2f", saldoInicial);
        }

        @Override
        public double consultarSaldo() {
            return saldoInicial;
        }

        @Override
        public String getTipoCuenta() {
            return "Cuenta Ahorros Personal";
        }

        @Override
        public double getTasaInteres() {
            return 2.5;
        }
    }

    public static class TarjetaDebito implements Tarjeta {
        @Override
        public String emitirTarjeta() {
            return "Tarjeta Débito Personal emitida (asociada a la Cuenta de Ahorros)";
        }

        @Override
        public double getLimiteCredito() {
            return 0.0; // Las tarjetas débito no manejan cupo de crédito
        }

        @Override
        public String getTipoTarjeta() {
            return "Tarjeta Débito Personal";
        }
    }

    public static class PrestamoPersonal implements Prestamo {
        @Override
        public String solicitarPrestamo(double monto) {
            return "Préstamo Personal de libre inversión solicitado por $" + String.format("%,.2f", monto);
        }

        @Override
        public double getTasaInteres() {
            return 14.5;
        }

        @Override
        public double getMontoMaximo() {
            return 20_000_000.0;
        }

        @Override
        public String getTipoPrestamo() {
            return "Préstamo Personal (libre inversión)";
        }
    }

    public static class SeguroPersonal implements Seguro {
        @Override
        public String contratarSeguro() {
            return "Seguro Personal contratado";
        }

        @Override
        public String getCobertura() {
            return "Vida individual y accidentes personales";
        }

        @Override
        public double getPrimaMensual() {
            return 35_000.0;
        }

        @Override
        public String getTipoSeguro() {
            return "Seguro Personal";
        }
    }
}
