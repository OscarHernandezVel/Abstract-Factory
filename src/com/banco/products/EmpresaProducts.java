package com.banco.products;

/**
 * Familia de productos concretos: EMPRESA.
 */
public final class EmpresaProducts {

    private EmpresaProducts() {
    }

    public static class CuentaEmpresarial implements Cuenta {
        private final double saldoInicial = 15_000_000.0;

        @Override
        public String abrirCuenta() {
            return "Cuenta Corriente Empresarial abierta con saldo inicial de $" + String.format("%,.2f", saldoInicial);
        }

        @Override
        public double consultarSaldo() {
            return saldoInicial;
        }

        @Override
        public String getTipoCuenta() {
            return "Cuenta Corriente Empresarial";
        }

        @Override
        public double getTasaInteres() {
            return 1.8;
        }
    }

    public static class TarjetaEmpresarial implements Tarjeta {
        @Override
        public String emitirTarjeta() {
            return "Tarjeta de Crédito Empresarial (corporativa) emitida";
        }

        @Override
        public double getLimiteCredito() {
            return 50_000_000.0;
        }

        @Override
        public String getTipoTarjeta() {
            return "Tarjeta Empresarial";
        }
    }

    public static class PrestamoEmpresarial implements Prestamo {
        @Override
        public String solicitarPrestamo(double monto) {
            return "Préstamo Empresarial (capital de trabajo) solicitado por $" + String.format("%,.2f", monto);
        }

        @Override
        public double getTasaInteres() {
            return 11.2;
        }

        @Override
        public double getMontoMaximo() {
            return 500_000_000.0;
        }

        @Override
        public String getTipoPrestamo() {
            return "Préstamo Empresarial (capital de trabajo)";
        }
    }

    public static class SeguroEmpresarial implements Seguro {
        @Override
        public String contratarSeguro() {
            return "Seguro Empresarial contratado";
        }

        @Override
        public String getCobertura() {
            return "Responsabilidad civil, activos fijos e interrupción de negocio";
        }

        @Override
        public double getPrimaMensual() {
            return 850_000.0;
        }

        @Override
        public String getTipoSeguro() {
            return "Seguro Empresarial";
        }
    }
}
