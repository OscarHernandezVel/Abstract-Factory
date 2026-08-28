package com.banco.products;

/**
 * Familia de productos concretos: PREMIUM.
 */
public final class PremiumProducts {

    private PremiumProducts() {
    }

    public static class CuentaPremium implements Cuenta {
        private final double saldoInicial = 100_000_000.0;

        @Override
        public String abrirCuenta() {
            return "Cuenta Premium (Banca Privada) abierta con saldo inicial de $" + String.format("%,.2f", saldoInicial);
        }

        @Override
        public double consultarSaldo() {
            return saldoInicial;
        }

        @Override
        public String getTipoCuenta() {
            return "Cuenta Premium / Banca Privada";
        }

        @Override
        public double getTasaInteres() {
            return 4.2;
        }
    }

    public static class TarjetaPremium implements Tarjeta {
        @Override
        public String emitirTarjeta() {
            return "Tarjeta Premium (categoría Infinite/Black) emitida con beneficios exclusivos";
        }

        @Override
        public double getLimiteCredito() {
            return 200_000_000.0;
        }

        @Override
        public String getTipoTarjeta() {
            return "Tarjeta Premium";
        }
    }

    public static class PrestamoPremium implements Prestamo {
        @Override
        public String solicitarPrestamo(double monto) {
            return "Préstamo Premium preferencial solicitado por $" + String.format("%,.2f", monto);
        }

        @Override
        public double getTasaInteres() {
            return 8.5;
        }

        @Override
        public double getMontoMaximo() {
            return 1_000_000_000.0;
        }

        @Override
        public String getTipoPrestamo() {
            return "Préstamo Premium preferencial";
        }
    }

    public static class SeguroPremium implements Seguro {
        @Override
        public String contratarSeguro() {
            return "Seguro Premium contratado";
        }

        @Override
        public String getCobertura() {
            return "Cobertura integral internacional: vida, salud y patrimonio";
        }

        @Override
        public double getPrimaMensual() {
            return 1_200_000.0;
        }

        @Override
        public String getTipoSeguro() {
            return "Seguro Premium";
        }
    }
}
