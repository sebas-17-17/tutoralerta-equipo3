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

public class vistaFichaEstudiante extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(vistaFichaEstudiante.class.getName());

    private JComboBox<String> cmbEstudiante;
    private JButton btnConsultar;
    private JButton btnLimpiar;
    private JButton btnVolver;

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
        initComponents();
        inicializarInterfaz();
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
