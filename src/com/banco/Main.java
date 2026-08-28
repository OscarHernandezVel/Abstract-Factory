package com.banco;

import com.banco.ai.GrokService;
import com.banco.factories.FabricaEmpresa;
import com.banco.factories.FabricaPersonal;
import com.banco.factories.FabricaPremium;
import com.banco.factories.FabricaProductosBancarios;
import com.banco.products.Cuenta;
import com.banco.products.Prestamo;
import com.banco.products.Seguro;
import com.banco.products.Tarjeta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Punto de entrada de la aplicación.
 *
 * GUI en Swing que orquesta:
 *  - El patrón Abstract Factory (FabricaProductosBancarios y sus 3 fábricas
 *    concretas: FabricaPersonal, FabricaEmpresa, FabricaPremium).
 *  - La API de Grok (xAI) para que una IA decida, a partir de una
 *    descripción en lenguaje natural, qué familia de productos bancarios
 *    corresponde al cliente, y para generar una recomendación final.
 *
 * Flujo:
 *  1) El usuario describe al cliente en lenguaje natural.
 *  2) Se consulta a Grok, que responde con PERSONAL / EMPRESA / PREMIUM.
 *  3) Con ese resultado se selecciona la fábrica concreta correspondiente
 *     (esto es el "creador" del Abstract Factory) y se instancian los
 *     4 productos de esa familia (Cuenta, Tarjeta, Prestamo, Seguro).
 *  4) Opcionalmente, se le pide a Grok una recomendación personalizada
 *     sobre los productos ya asignados.
 *
 * También se permite selección manual del tipo de cliente (sin IA), útil
 * para pruebas o cuando no se dispone de conexión con la API.
 */
public class Main extends JFrame {

    private final JTextArea txtDescripcion = new JTextArea(5, 40);
    private final JPasswordField txtApiKey = new JPasswordField(28);
    private final JComboBox<String> comboTipoManual =
            new JComboBox<>(new String[]{"PERSONAL", "EMPRESA", "PREMIUM"});
    private final JLabel lblTipoDetectado = new JLabel("Tipo de cliente detectado: -");
    private final JTextArea txtJustificacion = new JTextArea(3, 40);
    private final JTextArea txtProductos = new JTextArea(12, 50);
    private final JTextArea txtRecomendacion = new JTextArea(5, 50);
    private final JLabel lblEstado = new JLabel("Listo.");
    private final JButton btnAnalizarIA = new JButton("Analizar con IA (Grok)");
    private final JButton btnCrearManual = new JButton("Crear con selección manual");
    private final JButton btnRecomendacion = new JButton("Generar recomendación IA");

    private String tipoClienteActual = "";
    private String resumenProductosActual = "";

    public Main() {
        super("Sistema Bancario · Abstract Factory + IA (Grok)");
        initComponents();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(700, 650));
        pack();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(new EmptyBorder(10, 10, 10, 10));

        main.add(construirPanelApiKey());
        main.add(Box.createVerticalStrut(8));
        main.add(construirPanelDescripcion());
        main.add(Box.createVerticalStrut(8));
        main.add(construirPanelClasificacion());
        main.add(Box.createVerticalStrut(8));
        main.add(construirPanelProductos());
        main.add(Box.createVerticalStrut(8));
        main.add(construirPanelRecomendacion());

        JScrollPane scrollGeneral = new JScrollPane(main);
        scrollGeneral.setBorder(null);
        scrollGeneral.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollGeneral, BorderLayout.CENTER);
        add(lblEstado, BorderLayout.SOUTH);

        btnAnalizarIA.addActionListener(this::onAnalizarIA);
        btnCrearManual.addActionListener(this::onCrearManual);
        btnRecomendacion.addActionListener(this::onGenerarRecomendacion);
        btnRecomendacion.setEnabled(false);
    }

    private JPanel construirPanelApiKey() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Configuración · API Grok (xAI)"));
        panel.add(new JLabel("API Key:"));
        panel.add(txtApiKey);
        JLabel lblHint = new JLabel("(o defina la variable de entorno GROK_API_KEY)");
        lblHint.setFont(lblHint.getFont().deriveFont(Font.ITALIC, 11f));
        panel.add(lblHint);
        return panel;
    }

    private JPanel construirPanelDescripcion() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("1. Describa el perfil del cliente"));
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setToolTipText(
                "Ej: 'Persona con ingresos fijos que quiere ahorrar', " +
                "'Pyme de logística con 30 empleados', " +
                "'Cliente con alto patrimonio interesado en banca privada'");
        panel.add(new JScrollPane(txtDescripcion), BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotones.add(btnAnalizarIA);
        panelBotones.add(new JLabel("   Selección manual:"));
        panelBotones.add(comboTipoManual);
        panelBotones.add(btnCrearManual);
        panel.add(panelBotones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel construirPanelClasificacion() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("2. Resultado de la clasificación IA"));
        panel.add(lblTipoDetectado, BorderLayout.NORTH);
        txtJustificacion.setLineWrap(true);
        txtJustificacion.setWrapStyleWord(true);
        txtJustificacion.setEditable(false);
        txtJustificacion.setBackground(getBackground());
        panel.add(new JScrollPane(txtJustificacion), BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirPanelProductos() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("3. Productos generados (Abstract Factory)"));
        txtProductos.setEditable(false);
        txtProductos.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        panel.add(new JScrollPane(txtProductos), BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirPanelRecomendacion() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("4. Recomendación personalizada IA"));
        txtRecomendacion.setEditable(false);
        txtRecomendacion.setLineWrap(true);
        txtRecomendacion.setWrapStyleWord(true);
        panel.add(new JScrollPane(txtRecomendacion), BorderLayout.CENTER);

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBoton.add(btnRecomendacion);
        panel.add(panelBoton, BorderLayout.SOUTH);
        return panel;
    }

    // -----------------------------------------------------------------
    // Manejadores de eventos
    // -----------------------------------------------------------------

    private String resolveApiKey() {
        String key = new String(txtApiKey.getPassword());
        if (key.isBlank()) {
            key = System.getenv("GROK_API_KEY");
        }
        return key;
    }

    private void onAnalizarIA(ActionEvent e) {
        String descripcion = txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor describa el perfil del cliente.",
                    "Descripción requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String apiKey = resolveApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Debe ingresar una API Key de Grok (campo superior) o definir la variable\n" +
                            "de entorno GROK_API_KEY antes de continuar.",
                    "API Key requerida", JOptionPane.ERROR_MESSAGE);
            return;
        }

        setBusy(true, "Consultando a Grok para clasificar al cliente...");
        btnAnalizarIA.setEnabled(false);

        SwingWorker<GrokService.ClasificacionCliente, Void> worker = new SwingWorker<>() {
            @Override
            protected GrokService.ClasificacionCliente doInBackground() throws Exception {
                GrokService service = new GrokService(apiKey);
                return service.clasificarCliente(descripcion);
            }

            @Override
            protected void done() {
                btnAnalizarIA.setEnabled(true);
                try {
                    GrokService.ClasificacionCliente resultado = get();
                    lblTipoDetectado.setText("Tipo de cliente detectado: " + resultado.tipoCliente + " (IA)");
                    txtJustificacion.setText(resultado.justificacion);
                    comboTipoManual.setSelectedItem(resultado.tipoCliente);
                    crearProductosParaTipo(resultado.tipoCliente, descripcion);
                    setBusy(false, "Clasificación completada por IA.");
                } catch (Exception ex) {
                    setBusy(false, "Error al consultar Grok.");
                    JOptionPane.showMessageDialog(Main.this,
                            "No fue posible completar la clasificación con IA:\n" + causaLegible(ex),
                            "Error de conexión con Grok", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void onCrearManual(ActionEvent e) {
        String tipo = (String) comboTipoManual.getSelectedItem();
        String descripcion = txtDescripcion.getText().trim();
        lblTipoDetectado.setText("Tipo de cliente detectado: " + tipo + " (selección manual)");
        txtJustificacion.setText("Selección manual realizada por el usuario, sin intervención de IA.");
        crearProductosParaTipo(tipo, descripcion);
        setBusy(false, "Productos creados manualmente.");
    }

    private void onGenerarRecomendacion(ActionEvent e) {
        if (tipoClienteActual.isEmpty()) {
            return;
        }
        String apiKey = resolveApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Debe ingresar una API Key de Grok (campo superior) o definir la variable\n" +
                            "de entorno GROK_API_KEY antes de continuar.",
                    "API Key requerida", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String descripcion = txtDescripcion.getText().trim();

        setBusy(true, "Generando recomendación personalizada con IA...");
        btnRecomendacion.setEnabled(false);

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                GrokService service = new GrokService(apiKey);
                return service.generarRecomendacion(tipoClienteActual, descripcion, resumenProductosActual);
            }

            @Override
            protected void done() {
                btnRecomendacion.setEnabled(true);
                try {
                    txtRecomendacion.setText(get());
                    setBusy(false, "Recomendación generada.");
                } catch (Exception ex) {
                    setBusy(false, "Error al generar recomendación.");
                    JOptionPane.showMessageDialog(Main.this,
                            "No fue posible generar la recomendación:\n" + causaLegible(ex),
                            "Error de conexión con Grok", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    // -----------------------------------------------------------------
    // Núcleo del patrón Abstract Factory
    // -----------------------------------------------------------------

    /**
     * Selecciona la fábrica concreta según el tipo de cliente (determinado
     * por la IA o manualmente) y construye la familia completa de productos.
     * Esta es la única sección del código que "decide" qué familia usar;
     * el resto de la aplicación programa siempre contra las interfaces
     * abstractas (FabricaProductosBancarios, Cuenta, Tarjeta, Prestamo, Seguro).
     */
    private void crearProductosParaTipo(String tipo, String descripcion) {
        FabricaProductosBancarios fabrica = obtenerFabrica(tipo);
        tipoClienteActual = fabrica.getTipoCliente();

        Cuenta cuenta = fabrica.crearCuenta();
        Tarjeta tarjeta = fabrica.crearTarjeta();
        Prestamo prestamo = fabrica.crearPrestamo();
        Seguro seguro = fabrica.crearSeguro();

        StringBuilder sb = new StringBuilder();
        sb.append("== Familia de productos: ").append(fabrica.getTipoCliente()).append(" ==\n\n");

        sb.append("[CUENTA]\n");
        sb.append("  ").append(cuenta.abrirCuenta()).append('\n');
        sb.append("  Tipo         : ").append(cuenta.getTipoCuenta()).append('\n');
        sb.append("  Saldo actual : $").append(formato(cuenta.consultarSaldo())).append('\n');
        sb.append("  Tasa interés : ").append(cuenta.getTasaInteres()).append("%\n\n");

        sb.append("[TARJETA]\n");
        sb.append("  ").append(tarjeta.emitirTarjeta()).append('\n');
        sb.append("  Tipo           : ").append(tarjeta.getTipoTarjeta()).append('\n');
        sb.append("  Límite crédito : $").append(formato(tarjeta.getLimiteCredito())).append("\n\n");

        double montoSolicitado = prestamo.getMontoMaximo() * 0.5;
        sb.append("[PRÉSTAMO]\n");
        sb.append("  ").append(prestamo.solicitarPrestamo(montoSolicitado)).append('\n');
        sb.append("  Tipo          : ").append(prestamo.getTipoPrestamo()).append('\n');
        sb.append("  Tasa interés  : ").append(prestamo.getTasaInteres()).append("%\n");
        sb.append("  Monto máximo  : $").append(formato(prestamo.getMontoMaximo())).append("\n\n");

        sb.append("[SEGURO]\n");
        sb.append("  ").append(seguro.contratarSeguro()).append('\n');
        sb.append("  Tipo          : ").append(seguro.getTipoSeguro()).append('\n');
        sb.append("  Cobertura     : ").append(seguro.getCobertura()).append('\n');
        sb.append("  Prima mensual : $").append(formato(seguro.getPrimaMensual())).append('\n');

        resumenProductosActual = sb.toString();
        txtProductos.setText(resumenProductosActual);
        txtProductos.setCaretPosition(0);
        txtRecomendacion.setText("");
        btnRecomendacion.setEnabled(true);
    }

    /** Único punto de creación de fábricas concretas (Simple Factory auxiliar del Abstract Factory). */
    private FabricaProductosBancarios obtenerFabrica(String tipo) {
        return switch (tipo) {
            case "EMPRESA" -> new FabricaEmpresa();
            case "PREMIUM" -> new FabricaPremium();
            default -> new FabricaPersonal();
        };
    }

    // -----------------------------------------------------------------
    // Utilidades de UI
    // -----------------------------------------------------------------

    private String formato(double valor) {
        return String.format("%,.2f", valor);
    }

    private void setBusy(boolean busy, String mensaje) {
        lblEstado.setText(mensaje);
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    private String causaLegible(Exception ex) {
        Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
        return causa.getMessage() != null ? causa.getMessage() : causa.toString();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Se conserva el look and feel por defecto si falla.
        }
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
