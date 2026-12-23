
package vista;

import controlador.ControladorEstudiante;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class vistaMenuPrincipal extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger 
            = java.util.logging.Logger.getLogger(vistaMenuPrincipal.class.getName());
    
    public JButton btnEstudiantes;
    public JButton btnAsistencia;
    public JButton btnNotas;
    public JButton btnFichaEstudiante;
    public JButton btnSalir;
    
    private final ControladorEstudiante controlador;

    public vistaMenuPrincipal() {
        this(new ControladorEstudiante());
    }

    public vistaMenuPrincipal(ControladorEstudiante controlador) {
        this.controlador = controlador;
        initComponents();
        construirInterfaz();
        configurarEventos();
    }

    private void configurarEventos() {
        btnEstudiantes.addActionListener(e -> 
            abrirVentanaSecundaria(new vistaRegistroEstudiantes(this.controlador))
        );

        btnAsistencia.addActionListener(e -> 
            abrirVentanaSecundaria(new vistaRegistroAsistencia(this.controlador))
        );
        
        btnNotas.addActionListener(e -> 
            abrirVentanaSecundaria(new vistaRegistroNotas(this.controlador))
        );

        btnFichaEstudiante.addActionListener(e -> 
            abrirVentanaSecundaria(new vistaFichaEstudiante(this.controlador))
        );
        
        btnSalir.addActionListener(e -> {
            int opcion = javax.swing.JOptionPane.showConfirmDialog(
                    this,
                    "¿Está seguro/a que desea salir de TutorAlerta?",
                    "Confirmar salida",
                    javax.swing.JOptionPane.YES_NO_OPTION,
                    javax.swing.JOptionPane.QUESTION_MESSAGE
            );
            if (opcion == javax.swing.JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }
 
   private void construirInterfaz() {
        setTitle("TutorAlerta - Menú Principal");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());

        JPanel panelFondo = new JPanel(new BorderLayout(0, 20));
        panelFondo.setBackground(PaletaColores.FONDO_SUAVE);
        panelFondo.setBorder(BorderFactory.createEmptyBorder(30, 45, 30, 45));

        JPanel panelEncabezado = new JPanel(new GridLayout(3, 1, 0, 5));
        panelEncabezado.setOpaque(false);

        JLabel lblTitulo = new JLabel("TutorAlerta", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(PaletaColores.YALE_BLUE);

        JLabel lblSubtitulo = new JLabel("Alerta Temprana de Riesgo Académico", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSubtitulo.setForeground(PaletaColores.CHARCOAL_BROWN);

        JLabel lblInstruccion = new JLabel("Seleccione una opción:", SwingConstants.CENTER);
        lblInstruccion.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblInstruccion.setForeground(PaletaColores.TEXTO_SUBTIL);

        panelEncabezado.add(lblTitulo);
        panelEncabezado.add(lblSubtitulo);
        panelEncabezado.add(lblInstruccion);

        JPanel panelBotones = new JPanel(new GridLayout(5, 1, 0, 12));
        panelBotones.setOpaque(false);

        btnEstudiantes = crearBoton("Registrar Estudiantes", PaletaColores.BALTIC_BLUE, PaletaColores.TEXTO_CLARO);
        btnEstudiantes.setToolTipText("Administrar la nómina: registrar nuevos estudiantes o editar sus datos");

        btnAsistencia = crearBoton("Tomar Asistencia", PaletaColores.YALE_BLUE, PaletaColores.TEXTO_CLARO);
        btnAsistencia.setToolTipText("Gestionar la asistencia diaria del curso por fecha");

        btnNotas = crearBoton("Registrar Notas", PaletaColores.PALE_OAK, PaletaColores.CHARCOAL_BROWN);
        btnNotas.setToolTipText("Crear evaluaciones e ingresar o actualizar calificaciones");

        btnFichaEstudiante = crearBoton("Ficha del Estudiante", PaletaColores.ALMOND_SILK, PaletaColores.CHARCOAL_BROWN);
        btnFichaEstudiante.setToolTipText("Consultar asistencia, promedio, notas y fechas de falta por estudiante");

        btnSalir = crearBoton("Salir", PaletaColores.CHARCOAL_BROWN, PaletaColores.ALMOND_SILK);
        btnSalir.setToolTipText("Cerrar la aplicación TutorAlerta");

        panelBotones.add(btnEstudiantes);
        panelBotones.add(btnAsistencia);
        panelBotones.add(btnNotas);
        panelBotones.add(btnFichaEstudiante);
        panelBotones.add(btnSalir);

        JLabel lblPie = new JLabel("Pase el cursor sobre cada botón para ver detalles", SwingConstants.CENTER);
        lblPie.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPie.setForeground(PaletaColores.CHARCOAL_BROWN);

        panelFondo.add(panelEncabezado, BorderLayout.NORTH);
        panelFondo.add(panelBotones, BorderLayout.CENTER);
        panelFondo.add(lblPie, BorderLayout.SOUTH);

        getContentPane().add(panelFondo, BorderLayout.CENTER);

        setSize(450, 535);
        setLocationRelativeTo(null);
    }

    private JButton crearBoton(String texto, Color colorFondo, Color colorTexto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        boton.setBackground(colorFondo);
        boton.setForeground(colorTexto);
        boton.setFocusPainted(false);
        boton.setContentAreaFilled(false); // <-- Quita el brillo de Nimbus
        boton.setOpaque(true);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }
    
    private void abrirVentanaSecundaria(javax.swing.JFrame ventana) {
        ventana.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        ventana.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                vistaMenuPrincipal.this.setVisible(true);
                vistaMenuPrincipal.this.toFront();
            }
        });
        this.setVisible(false);
        ventana.setVisible(true);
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
        java.awt.EventQueue.invokeLater(() -> new vistaMenuPrincipal().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
