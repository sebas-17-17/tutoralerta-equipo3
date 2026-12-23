package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import controlador.ControladorEstudiante;
import controlador.ControladorEvaluacion;
import controlador.ControladorNota;
import controlador.ControladorSesion;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.swing.JOptionPane;
import lectura.LectoresCsv.LectorEstudiantesCsv;
import lectura.RutasDatos;
import modelo.Asistencia;
import modelo.Estudiante;
import modelo.Evaluacion;
import modelo.Nota;

public class vistaFichaEstudiante extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(vistaFichaEstudiante.class.getName());
    private final ControladorEstudiante controladorEstudiante;
    private final ControladorSesion controladorSesion;
    private final ControladorNota controladorNota;
    private final List<Estudiante> estudiantesCargados = new ArrayList<>();
    private JComboBox<String> cmbEstudiante;
    private JButton btnConsultar;
    private JButton btnLimpiar;
    private JButton btnVolver;
    private JButton btnVerRiesgo;

    private JLabel lblValorAsistencia;
    private JLabel lblDetalleAsistencia;
    private JLabel lblValorPromedio;
    private JLabel lblDetallePromedio;
    private JLabel lblEstadoAyuda;

    private DefaultTableModel modeloNotas;
    private JTable tablaNotas;
    private DefaultListModel<String> modeloInasistencias;
    private JList<String> listaInasistencias;

    public vistaFichaEstudiante() {
        this(new ControladorEstudiante());
    }

    public vistaFichaEstudiante(ControladorEstudiante controladorEstudiante) {
        this.controladorEstudiante = controladorEstudiante != null
                ? controladorEstudiante
                : new ControladorEstudiante();
        this.controladorSesion = new ControladorSesion(this.controladorEstudiante);
        this.controladorNota = new ControladorNota(this.controladorEstudiante);
        initComponents();
        inicializarInterfaz();
        cargarEstudiantesEnCombo();
        configurarEventosFicha();
    }

    private void inicializarInterfaz() {
        setTitle("TutorAlerta - Ficha del Estudiante");
        setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);

        JPanel panelRaiz = new JPanel(new BorderLayout(0, 10));
        panelRaiz.setBackground(PaletaColores.FONDO_SUAVE);

        // Barra superior de guía con PaletaColores
        lblEstadoAyuda = new JLabel(
                "Seleccione un estudiante y presione Consultar para ver asistencia, promedio, notas y faltas.");
        PaletaColores.estilizarBarraGuia(lblEstadoAyuda);
        panelRaiz.add(lblEstadoAyuda, BorderLayout.NORTH);

        // Cuerpo principal
        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setBackground(PaletaColores.FONDO_SUAVE);
        cuerpo.setBorder(new EmptyBorder(6, 18, 10, 18));

        // Título y selector de estudiante
        JPanel cabecera = new JPanel(new BorderLayout(0, 10));
        cabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Ficha del Estudiante");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(PaletaColores.YALE_BLUE);
        cabecera.add(lblTitulo, BorderLayout.NORTH);

        JPanel filaSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filaSelector.setOpaque(false);

        JLabel lblSelector = new JLabel("Estudiante:");
        lblSelector.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSelector.setForeground(PaletaColores.CHARCOAL_BROWN);

        cmbEstudiante = new JComboBox<>();
        cmbEstudiante.setPreferredSize(new Dimension(320, 32));
        cmbEstudiante.setBackground(Color.WHITE);
        cmbEstudiante.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbEstudiante.setToolTipText("Elija el estudiante a consultar para preparar la tutoría");

        btnConsultar = new JButton("Consultar");
        PaletaColores.estilizarBotonSecundario(btnConsultar);
        btnConsultar.setToolTipText("Cargar indicadores académicos, calificaciones y fechas de inasistencia");

        btnLimpiar = new JButton("Limpiar");
        PaletaColores.estilizarBotonAuxiliar(btnLimpiar);
        btnLimpiar.setToolTipText("Restablecer los indicadores y detalles mostrados en la ficha");

        filaSelector.add(lblSelector);
        filaSelector.add(cmbEstudiante);
        filaSelector.add(btnConsultar);
        filaSelector.add(btnLimpiar);
        btnVerRiesgo = new JButton("Ver en riesgo");
        PaletaColores.estilizarBotonPrimario(btnVerRiesgo);
        btnVerRiesgo.setToolTipText("Abrir la lista general de estudiantes en riesgo académico");
        filaSelector.add(btnVerRiesgo);
        cabecera.add(filaSelector, BorderLayout.CENTER);

        cuerpo.add(cabecera, BorderLayout.NORTH);

        // Indicadores principales (Asistencia y Promedio)
        JPanel panelIndicadores = new JPanel(new GridLayout(1, 2, 14, 0));
        panelIndicadores.setOpaque(false);

        lblValorAsistencia = new JLabel("Sin datos", SwingConstants.CENTER);
        lblValorAsistencia.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValorAsistencia.setForeground(PaletaColores.YALE_BLUE);
        lblValorAsistencia.setToolTipText(
                "Porcentaje de asistencia (1 decimal). Muestra 'Sin datos' si no hay sesiones registradas.");

        lblDetalleAsistencia = new JLabel("Sin sesiones registradas", SwingConstants.CENTER);
        lblDetalleAsistencia.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDetalleAsistencia.setForeground(PaletaColores.TEXTO_SUBTIL);

        panelIndicadores.add(crearTarjetaIndicador(
                "Porcentaje de Asistencia", lblValorAsistencia, lblDetalleAsistencia));

        lblValorPromedio = new JLabel("Sin notas", SwingConstants.CENTER);
        lblValorPromedio.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValorPromedio.setForeground(PaletaColores.BALTIC_BLUE);
        lblValorPromedio.setToolTipText(
                "Promedio sobre 20 (2 decimales). Muestra 'Sin notas' si el estudiante no tiene calificaciones.");

        lblDetallePromedio = new JLabel("Escala sobre 20", SwingConstants.CENTER);
        lblDetallePromedio.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDetallePromedio.setForeground(PaletaColores.TEXTO_SUBTIL);

        panelIndicadores.add(crearTarjetaIndicador(
                "Promedio General", lblValorPromedio, lblDetallePromedio));

        // Detalle inferior: Calificaciones y Fechas de Inasistencia
        JPanel panelDetalle = new JPanel(new GridLayout(1, 2, 14, 0));
        panelDetalle.setOpaque(false);

        modeloNotas = new DefaultTableModel(new Object[]{"Evaluación / ID", "Calificación (/20)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaNotas = new JTable(modeloNotas);
        tablaNotas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaNotas.setToolTipText("Todas las calificaciones registradas del estudiante sobre 20");
        PaletaColores.estilizarTabla(tablaNotas);

        JScrollPane scrollNotas = new JScrollPane(tablaNotas);
        scrollNotas.getViewport().setBackground(Color.WHITE);
        panelDetalle.add(crearContenedorDetalle("Calificaciones", scrollNotas));

        modeloInasistencias = new DefaultListModel<>();
        listaInasistencias = new JList<>(modeloInasistencias);
        listaInasistencias.setBackground(Color.WHITE);
        listaInasistencias.setForeground(PaletaColores.CHARCOAL_BROWN);
        listaInasistencias.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        listaInasistencias.setToolTipText(
                "Fechas de inasistencia ordenadas de la más reciente a la más antigua");

        JScrollPane scrollFaltas = new JScrollPane(listaInasistencias);
        scrollFaltas.getViewport().setBackground(Color.WHITE);
        panelDetalle.add(crearContenedorDetalle(
                "Fechas de Inasistencia (más reciente a más antigua)", scrollFaltas));

        JPanel centroContenidos = new JPanel(new BorderLayout(0, 12));
        centroContenidos.setOpaque(false);
        centroContenidos.add(panelIndicadores, BorderLayout.NORTH);
        centroContenidos.add(panelDetalle, BorderLayout.CENTER);
        cuerpo.add(centroContenidos, BorderLayout.CENTER);

        // Pie con botón Volver y nota guía
        JPanel pie = new JPanel(new BorderLayout(0, 6));
        pie.setOpaque(false);

        JPanel filaVolver = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        filaVolver.setOpaque(false);
        btnVolver = new JButton("Volver");
        PaletaColores.estilizarBotonSalir(btnVolver);
        btnVolver.setToolTipText("Regresar al menú principal");
        filaVolver.add(btnVolver);

        JLabel lblPieAyuda = new JLabel("Pase el cursor sobre cada elemento para ver detalles", SwingConstants.CENTER);
        lblPieAyuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPieAyuda.setForeground(PaletaColores.TEXTO_SUBTIL);

        pie.add(filaVolver, BorderLayout.NORTH);
        pie.add(lblPieAyuda, BorderLayout.SOUTH);
        cuerpo.add(pie, BorderLayout.SOUTH);

        panelRaiz.add(cuerpo, BorderLayout.CENTER);
        setContentPane(panelRaiz);
        revalidate();
        repaint();
    }
    private void cargarEstudiantesEnCombo() {
        try {
            if (controladorEstudiante.getListaEstudiantes().isEmpty()) {
                Path archivoEstudiantes = RutasDatos.obtenerArchivoEstudiantes();
                if (Files.isRegularFile(archivoEstudiantes)) {
                    controladorEstudiante.cargarDatosIniciales(new LectorEstudiantesCsv(archivoEstudiantes));
                }
            }
        } catch (RuntimeException ex) {
            lblEstadoAyuda.setText("Aviso al cargar estudiantes: " + ex.getMessage());
        }

        estudiantesCargados.clear();
        estudiantesCargados.addAll(controladorEstudiante.ordenPorApellido());

        cmbEstudiante.removeAllItems();
        if (estudiantesCargados.isEmpty()) {
            cmbEstudiante.setEnabled(false);
            btnConsultar.setEnabled(false);
            btnLimpiar.setEnabled(false);
            lblEstadoAyuda.setText("No hay estudiantes registrados para consultar.");
            return;
        }

        for (Estudiante est : estudiantesCargados) {
            cmbEstudiante.addItem(est.apellidos() + " " + est.nombres() + " (" + est.cedula() + ")");
        }
        cmbEstudiante.setSelectedIndex(0);
        cmbEstudiante.setEnabled(true);
        btnConsultar.setEnabled(true);
        btnLimpiar.setEnabled(true);
        lblEstadoAyuda.setText(
                "Seleccione un estudiante y presione Consultar para ver asistencia, promedio, notas y faltas.");
    }
    private void configurarEventosFicha() {
        btnConsultar.addActionListener(e -> consultarFichaEstudiante());
        btnLimpiar.addActionListener(e -> limpiarFicha());
        btnVolver.addActionListener(e -> dispose());
        btnVerRiesgo.addActionListener(e -> {
            vistaEstudiantesRiesgo ventanaRiesgo = new vistaEstudiantesRiesgo(controladorEstudiante);
            ventanaRiesgo.setLocationRelativeTo(this);
            ventanaRiesgo.setVisible(true);
        });
    }
    private void consultarFichaEstudiante() {
        int indice = cmbEstudiante.getSelectedIndex();
        if (estudiantesCargados.isEmpty() || indice < 0 || indice >= estudiantesCargados.size()) {
            mostrarError("Seleccione un estudiante válido antes de consultar.");
            return;
        }

        Estudiante seleccionado = estudiantesCargados.get(indice);
        String cedula = seleccionado.cedula();
        if (!controladorEstudiante.esCedulaValida(cedula) || !controladorEstudiante.existeCedula(cedula)) {
            mostrarError("El estudiante seleccionado no tiene una cédula válida registrada.");
            return;
        }

        try {
            // 1. Asistencias e inasistencias desde archivos asistencia_AAAA-MM-DD.csv
            int sesionesPresentes = 0;
            int sesionesRegistradas = 0;
            List<LocalDate> fechasFaltas = new ArrayList<>();

            Path carpetaAsistencias = RutasDatos.obtenerCarpetaAsistencias();
            if (Files.isDirectory(carpetaAsistencias)) {
                List<Path> archivosAsistencia;
                try (Stream<Path> stream = Files.list(carpetaAsistencias)) {
                    archivosAsistencia = stream
                            .filter(Files::isRegularFile)
                            .filter(p -> {
                                String nombre = p.getFileName().toString();
                                return nombre.startsWith("asistencia_") && nombre.endsWith(".csv");
                            })
                            .toList();
                }

                for (Path archivo : archivosAsistencia) {
                    String nombreArchivo = archivo.getFileName().toString();
                    String textoFecha = nombreArchivo.substring(
                            "asistencia_".length(),
                            nombreArchivo.length() - ".csv".length()
                    );
                    LocalDate fecha = controladorSesion.validarFecha(textoFecha);
                    for (Asistencia asistencia : controladorSesion.obtenerAsistenciasFecha(fecha)) {
                        if (asistencia.cedulaEstudiante().equals(cedula)) {
                            sesionesRegistradas++;
                            if (asistencia.presente()) {
                                sesionesPresentes++;
                            } else {
                                fechasFaltas.add(fecha);
                            }
                        }
                    }
                }
            }

            String textoAsistencia = controladorSesion.formatearPorcentajeAsistencia(
                    sesionesPresentes, sesionesRegistradas);
            lblValorAsistencia.setText(textoAsistencia);
            if (sesionesRegistradas == 0) {
                lblDetalleAsistencia.setText("Sin sesiones registradas");
            } else {
                lblDetalleAsistencia.setText(
                        sesionesPresentes + " presentes de " + sesionesRegistradas + " sesiones");
            }

            modeloInasistencias.clear();
            List<LocalDate> faltasOrdenadas = controladorSesion.ordenarFechasInasistenciaDesc(fechasFaltas);
            if (faltasOrdenadas.isEmpty()) {
                modeloInasistencias.addElement("Sin inasistencias registradas");
            } else {
                for (LocalDate fechaFalta : faltasOrdenadas) {
                    modeloInasistencias.addElement(fechaFalta.toString());
                }
            }

            // 2. Calificaciones y promedio desde evaluaciones y notas
            ControladorEvaluacion ctrlEvaluacion = new ControladorEvaluacion();
            List<Evaluacion> evaluaciones = ctrlEvaluacion.obtenerEvaluaciones();
            List<String[]> filasNotas = new ArrayList<>();
            List<Double> valoresNotas = new ArrayList<>();

            for (Evaluacion evaluacion : evaluaciones) {
                for (Nota nota : controladorNota.obtenerNotasEvaluacion(evaluacion.id_Evaluacion())) {
                    if (nota.cedulaEstudiante().equals(cedula)) {
                        filasNotas.add(new String[]{
                            evaluacion.nombre() + " (ID " + evaluacion.id_Evaluacion() + ")",
                            String.format(java.util.Locale.US, "%.2f", nota.calificacion()).replace('.', ',')
                        });
                        valoresNotas.add(nota.calificacion());
                    }
                }
            }

            List<Double> detalleNotas = controladorNota.obtenerDetalleNotas(valoresNotas);
            String textoPromedio = controladorNota.formatearPromedio(detalleNotas);
            lblValorPromedio.setText(textoPromedio);
            lblDetallePromedio.setText(detalleNotas.isEmpty()
                    ? "Sin calificaciones registradas"
                    : "Escala sobre 20 (" + detalleNotas.size() + " calificación(es))");

            modeloNotas.setRowCount(0);
            for (String[] fila : filasNotas) {
                modeloNotas.addRow(fila);
            }
            if (modeloNotas.getRowCount() == 0) {
                modeloNotas.addRow(new Object[]{"Sin calificaciones", "Sin notas"});
            }

            lblEstadoAyuda.setText("Ficha consultada: " + seleccionado.apellidos() + " "
                    + seleccionado.nombres() + " (" + cedula + ").");
        } catch (IOException | IllegalArgumentException | IllegalStateException ex) {
            mostrarError("No se pudo consultar la ficha del estudiante: " + ex.getMessage());
        }
    }
    private void limpiarFicha() {
        lblValorAsistencia.setText("Sin datos");
        lblDetalleAsistencia.setText("Sin sesiones registradas");
        lblValorPromedio.setText("Sin notas");
        lblDetallePromedio.setText("Escala sobre 20");
        modeloNotas.setRowCount(0);
        modeloInasistencias.clear();
        lblEstadoAyuda.setText(
                "Ficha restablecida. Seleccione un estudiante y presione Consultar.");
    }

    private void mostrarError(String mensaje) {
        lblEstadoAyuda.setText(mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "Aviso - Ficha del Estudiante", JOptionPane.WARNING_MESSAGE);
    }
    private JPanel crearTarjetaIndicador(String titulo, JLabel lblPrincipal, JLabel lblSecundario) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 4));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PaletaColores.PALE_OAK, 1),
                new EmptyBorder(12, 14, 12, 14)));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitulo.setForeground(PaletaColores.YALE_BLUE);

        tarjeta.add(lblTitulo, BorderLayout.NORTH);
        tarjeta.add(lblPrincipal, BorderLayout.CENTER);
        tarjeta.add(lblSecundario, BorderLayout.SOUTH);
        return tarjeta;
    }

    private JPanel crearContenedorDetalle(String titulo, JScrollPane contenido) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PaletaColores.PALE_OAK, 1),
                new EmptyBorder(10, 10, 10, 10)));

        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(PaletaColores.YALE_BLUE);

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(contenido, BorderLayout.CENTER);
        return panel;
    }

    public JComboBox<String> getCmbEstudiante() {
        return cmbEstudiante;
    }

    public JButton getBtnConsultar() {
        return btnConsultar;
    }

    public JButton getBtnLimpiar() {
        return btnLimpiar;
    }

    public JButton getBtnVolver() {
        return btnVolver;
    }

    public JLabel getLblValorAsistencia() {
        return lblValorAsistencia;
    }

    public JLabel getLblDetalleAsistencia() {
        return lblDetalleAsistencia;
    }

    public JLabel getLblValorPromedio() {
        return lblValorPromedio;
    }

    public JLabel getLblDetallePromedio() {
        return lblDetallePromedio;
    }

    public JLabel getLblEstadoAyuda() {
        return lblEstadoAyuda;
    }

    public DefaultTableModel getModeloNotas() {
        return modeloNotas;
    }

    public JTable getTablaNotas() {
        return tablaNotas;
    }

    public DefaultListModel<String> getModeloInasistencias() {
        return modeloInasistencias;
    }

    public JList<String> getListaInasistencias() {
        return listaInasistencias;
    }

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
public static void main(String args[]) {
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

        java.awt.EventQueue.invokeLater(() -> new vistaFichaEstudiante().setVisible(true));
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
