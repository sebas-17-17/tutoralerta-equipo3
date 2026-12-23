
package vista;

import controlador.ControladorEstudiante;
import controlador.ControladorEvaluacion;
import controlador.ControladorNota;
import controlador.ControladorRiesgo;
import controlador.ControladorSesion;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import lectura.RutasDatos;
import modelo.Asistencia;
import modelo.Estudiante;
import modelo.Evaluacion;
import modelo.Nota;
import modelo.RegistroRiesgo;

public class vistaEstudiantesRiesgo extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(vistaEstudiantesRiesgo.class.getName());
    private static final Color RIESGO_ALTO = new Color(150, 60, 54);
    private static final Color RIESGO_MEDIO = new Color(140, 96, 30);
    private static final Color FONDO_RIESGO_ALTO = new Color(242, 222, 218);
    private static final Color FONDO_RIESGO_MEDIO = new Color(243, 232, 210);
    private static final Color FONDO_TOTAL = new Color(228, 233, 237);

    private JTable tblEstudiantesRiesgo;
    private DefaultTableModel modeloTabla;
    private JButton btnCargarLista;
    private JButton btnVolver;
    private JLabel lblTotalRiesgo;
    private JLabel lblRiesgoAlto;
    private JLabel lblRiesgoMedio;
    private JLabel lblMensaje;
    
    private ControladorRiesgo controladorRiesgo;
    private List<RegistroRiesgo> registrosEstudiantes;
    
    private final ControladorEstudiante controladorEstudiante;
    private final ControladorEvaluacion controladorEvaluacion;
    private final ControladorNota controladorNota;
    private final ControladorSesion controladorSesion;

    
    public vistaEstudiantesRiesgo() {
        this(new ControladorEstudiante());
    }

    public vistaEstudiantesRiesgo(ControladorEstudiante controladorEstudiante) {
        this.controladorEstudiante = (controladorEstudiante != null)
                ? controladorEstudiante
                : new ControladorEstudiante();
        this.controladorEvaluacion = new ControladorEvaluacion();
        this.controladorNota = new ControladorNota(this.controladorEstudiante);
        this.controladorSesion = new ControladorSesion(this.controladorEstudiante);
        this.controladorRiesgo = new ControladorRiesgo();

        initComponents();
        configurarVista();
        configurarEventos();
    }
    
    private void configurarEventos() {
        btnCargarLista.addActionListener(e -> cargarEstudiantesEnRiesgo());
        btnVolver.addActionListener(e -> dispose());

        tblEstudiantesRiesgo.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected && value != null) {
                    String nivel = value.toString();
                    if ("Alto".equals(nivel)) {
                        c.setBackground(FONDO_RIESGO_ALTO);
                        c.setForeground(RIESGO_ALTO);
                    } else if ("Medio".equals(nivel)) {
                        c.setBackground(FONDO_RIESGO_MEDIO);
                        c.setForeground(RIESGO_MEDIO);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });
    }

    private void cargarEstudiantesEnRiesgo() {
        modeloTabla.setRowCount(0);

        List<Estudiante> estudiantes = controladorEstudiante.getListaEstudiantes();
        if (estudiantes.isEmpty()) {
            lblTotalRiesgo.setText("0");
            lblRiesgoAlto.setText("0");
            lblRiesgoMedio.setText("0");
            lblMensaje.setText("No hay estudiantes registrados en el sistema.");
            return;
        }

        try {
            // 1. Agrupar todas las notas por cédula
            Map<String, List<Double>> notasPorCedula = new HashMap<>();
            List<Evaluacion> evaluaciones = controladorEvaluacion.obtenerEvaluaciones();
            for (Evaluacion ev : evaluaciones) {
                List<Nota> notas = controladorNota.obtenerNotasEvaluacion(ev.id_Evaluacion());
                for (Nota nota : notas) {
                    notasPorCedula
                            .computeIfAbsent(nota.cedulaEstudiante(), k -> new ArrayList<>())
                            .add(nota.calificacion());
                }
            }

            // 2. Agrupar todas las asistencias por cédula
            Map<String, int[]> asistenciaPorCedula = new HashMap<>();
            Path carpetaAsistencias = RutasDatos.obtenerCarpetaAsistencias();
            if (Files.isDirectory(carpetaAsistencias)) {
                try (Stream<Path> archivos = Files.list(carpetaAsistencias)) {
                    List<Path> csvs = archivos
                            .filter(a -> a.getFileName().toString().startsWith("asistencia_"))
                            .filter(a -> a.getFileName().toString().endsWith(".csv"))
                            .toList();

                    for (Path archivo : csvs) {
                        String nombre = archivo.getFileName().toString();
                        String textoFecha = nombre.substring(
                                "asistencia_".length(),
                                nombre.length() - ".csv".length());
                        LocalDate fecha = controladorSesion.validarFecha(textoFecha);

                        for (Asistencia a : controladorSesion.obtenerAsistenciasFecha(fecha)) {
                            int[] conteo = asistenciaPorCedula.computeIfAbsent(
                                    a.cedulaEstudiante(), k -> new int[2]);
                            conteo[1]++; // total registradas
                            if (a.presente()) {
                                conteo[0]++; // presentes
                            }
                        }
                    }
                }
            }

            // 3. Construir la lista de RegistroRiesgo para cada estudiante
            List<RegistroRiesgo> todosLosRegistros = new ArrayList<>();
            for (Estudiante est : estudiantes) {
                List<Double> calificaciones = notasPorCedula.get(est.cedula());
                Double promedio = (calificaciones != null && !calificaciones.isEmpty())
                        ? controladorNota.calcularPromedio(calificaciones)
                        : null;

                int[] conteo = asistenciaPorCedula.get(est.cedula());
                Double porcentajeAsistencia = (conteo != null && conteo[1] > 0)
                        ? controladorSesion.calcularPorcentajeAsistencia(conteo[0], conteo[1])
                        : null;

                todosLosRegistros.add(new RegistroRiesgo(
                        est.cedula(),
                        est.apellidos(),
                        est.nombres(),
                        porcentajeAsistencia,
                        promedio
                ));
            }

            // 4. Filtrar y ordenar 
            List<RegistroRiesgo> enRiesgo = controladorRiesgo.filtrarYOrdenarRiesgo(todosLosRegistros);

            int totalAlto = 0;
            int totalMedio = 0;
            for (RegistroRiesgo reg : enRiesgo) {
                String nivel = controladorRiesgo.clasificarRiesgo(
                        reg.porcentajeAsistencia(),
                        reg.promedio()
                );

                if ("Alto".equals(nivel)) {
                    totalAlto++;
                } else if ("Medio".equals(nivel)) {
                    totalMedio++;
                }

                String asistenciaTexto = (reg.porcentajeAsistencia() != null)
                        ? String.format("%.1f%%", reg.porcentajeAsistencia()).replace('.', ',')
                        : "Sin datos";
                String promedioTexto = (reg.promedio() != null)
                        ? String.format("%.2f", reg.promedio()).replace('.', ',')
                        : "Sin notas";

                modeloTabla.addRow(new Object[]{
                    reg.cedula(),
                    reg.apellido(),
                    reg.nombre(),
                    asistenciaTexto,
                    promedioTexto,
                    nivel
                });
            }

            lblTotalRiesgo.setText(String.valueOf(enRiesgo.size()));
            lblRiesgoAlto.setText(String.valueOf(totalAlto));
            lblRiesgoMedio.setText(String.valueOf(totalMedio));

            if (enRiesgo.isEmpty()) {
                lblMensaje.setText("No hay estudiantes en situación de riesgo académico.");
            } else {
                lblMensaje.setText("Se encontraron " + enRiesgo.size() + " estudiante(s) en riesgo académico.");
            }

        } catch (IOException ex) {
            lblMensaje.setText("Error al leer los archivos de datos: " + ex.getMessage());
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar los datos de riesgo:\n" + ex.getMessage(),
                    "Error de lectura",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    

    private void configurarVista() {
        setTitle("TutorAlerta - Estudiantes en riesgo");
        setSize(950, 600);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBackground(PaletaColores.FONDO_SUAVE);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        setContentPane(panelPrincipal);

        JPanel panelSuperior = new JPanel();
        panelSuperior.setLayout(new BoxLayout(panelSuperior, BoxLayout.Y_AXIS));
        panelSuperior.setBackground(PaletaColores.FONDO_SUAVE);

        JLabel lblTitulo = new JLabel("ESTUDIANTES EN RIESGO ACADÉMICO");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(PaletaColores.YALE_BLUE);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblDescripcion = new JLabel("Consulta de estudiantes que requieren seguimiento académico.");
        lblDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDescripcion.setForeground(PaletaColores.TEXTO_SUBTIL);
        lblDescripcion.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelSuperior.add(lblTitulo);
        panelSuperior.add(Box.createVerticalStrut(8));
        panelSuperior.add(lblDescripcion);
        panelSuperior.add(Box.createVerticalStrut(15));

        btnCargarLista = new JButton("Cargar lista");
        PaletaColores.estilizarBotonPrimario(btnCargarLista);
        btnCargarLista.setPreferredSize(new Dimension(150, 38));
        btnCargarLista.setBorderPainted(false);
        btnCargarLista.setToolTipText("Consulta y muestra los estudiantes en riesgo académico.");

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBoton.setBackground(PaletaColores.FONDO_SUAVE);
        panelBoton.add(btnCargarLista);
        panelSuperior.add(panelBoton);
        panelSuperior.add(Box.createVerticalStrut(15));

        JPanel panelResumen = new JPanel(new GridLayout(1, 3, 15, 0));
        panelResumen.setBackground(PaletaColores.FONDO_SUAVE);

        lblTotalRiesgo = new JLabel("0");
        lblRiesgoAlto = new JLabel("0");
        lblRiesgoMedio = new JLabel("0");

        panelResumen.add(crearIndicador("Estudiantes en riesgo", lblTotalRiesgo, PaletaColores.YALE_BLUE, FONDO_TOTAL));
        panelResumen.add(crearIndicador("Riesgo Alto", lblRiesgoAlto, RIESGO_ALTO, FONDO_RIESGO_ALTO));
        panelResumen.add(crearIndicador("Riesgo Medio", lblRiesgoMedio, RIESGO_MEDIO, FONDO_RIESGO_MEDIO));

        panelSuperior.add(panelResumen);
        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);

        String[] columnas = {"Cédula", "Apellido", "Nombre", "Asistencia (%)", "Promedio", "Nivel de riesgo"};

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tblEstudiantesRiesgo = new JTable(modeloTabla);
        PaletaColores.estilizarTabla(tblEstudiantesRiesgo);
        tblEstudiantesRiesgo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblEstudiantesRiesgo.setBackground(Color.WHITE);
        tblEstudiantesRiesgo.setRowHeight(32);
        tblEstudiantesRiesgo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblEstudiantesRiesgo.getTableHeader().setPreferredSize(new Dimension(0, 35));
        tblEstudiantesRiesgo.getTableHeader().setReorderingAllowed(false);

        int[] anchos = {120, 130, 130, 110, 100, 120};
        for (int i = 0; i < anchos.length; i++) {
            tblEstudiantesRiesgo.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        JScrollPane scrollTabla = new JScrollPane(tblEstudiantesRiesgo);
        scrollTabla.setBorder(BorderFactory.createLineBorder(PaletaColores.PALE_OAK));
        scrollTabla.getViewport().setBackground(Color.WHITE);
        panelPrincipal.add(scrollTabla, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));
        panelInferior.setBackground(PaletaColores.FONDO_SUAVE);

        JPanel panelLeyenda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelLeyenda.setBackground(PaletaColores.FONDO_SUAVE);
        panelLeyenda.add(crearLeyenda("Riesgo Alto", RIESGO_ALTO));
        panelLeyenda.add(Box.createHorizontalStrut(15));
        panelLeyenda.add(crearLeyenda("Riesgo Medio", RIESGO_MEDIO));
        panelInferior.add(panelLeyenda, BorderLayout.NORTH);

        lblMensaje = new JLabel("Presione Cargar lista para consultar los estudiantes.");
        PaletaColores.estilizarBarraGuia(lblMensaje);
        panelInferior.add(lblMensaje, BorderLayout.CENTER);

        btnVolver = new JButton("Volver");
        PaletaColores.estilizarBotonSalir(btnVolver);
        btnVolver.setPreferredSize(new Dimension(150, 38));
        btnVolver.setBorderPainted(false);
        btnVolver.setToolTipText("Regresa al menú principal de TutorAlerta.");
        panelInferior.add(btnVolver, BorderLayout.EAST);
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    private JPanel crearIndicador(String titulo, JLabel valor, Color colorTexto, Color colorFondo) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(colorFondo);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        JLabel etiquetaTitulo = new JLabel(titulo);
        etiquetaTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        etiquetaTitulo.setForeground(colorTexto);
        etiquetaTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        valor.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valor.setForeground(colorTexto);
        valor.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(etiquetaTitulo);
        panel.add(Box.createVerticalStrut(5));
        panel.add(valor);
        return panel;
    }

    private JPanel crearLeyenda(String texto, Color color) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panel.setBackground(PaletaColores.FONDO_SUAVE);

        JPanel cuadroColor = new JPanel();
        cuadroColor.setBackground(color);
        cuadroColor.setPreferredSize(new Dimension(14, 14));

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiqueta.setForeground(PaletaColores.TEXTO_SUBTIL);

        panel.add(cuadroColor);
        panel.add(etiqueta);
        return panel;
    }
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new vistaEstudiantesRiesgo().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
