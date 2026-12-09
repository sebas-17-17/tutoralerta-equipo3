package vista;

import controlador.ControladorEstudiante;
import controlador.ControladorSesion;
import java.awt.Color;
import java.awt.Font;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Estudiante;

public class vistaRegistroAsistencia extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(vistaRegistroAsistencia.class.getName());
    private final ControladorEstudiante controlador;
    private final ControladorSesion controladorSesion;
    
    
    
    /**
     * Creates new form vistaRegistroAsistencia
     */
    public vistaRegistroAsistencia() {
        this(new ControladorEstudiante());
    }
    
    public vistaRegistroAsistencia(ControladorEstudiante controlador) {
        this.controlador = controlador;
        this.controladorSesion = new ControladorSesion(controlador);
        initComponents();
        aplicarPaleta();
        btnMarcarTodos.setEnabled(false);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        txtFecha.setText(LocalDate.now().toString());

        txtFecha.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                btnMarcarTodos.setEnabled(false);
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                btnMarcarTodos.setEnabled(false);
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                btnMarcarTodos.setEnabled(false);
            }
        });

        configurarEstiloTabla();
        configurarGuia();
        tblAsistencia.getModel().addTableModelListener(new javax.swing.event.TableModelListener() {
            @Override
            public void tableChanged(javax.swing.event.TableModelEvent e) {
                int row = e.getFirstRow();
                int col = e.getColumn();

                if (row >= 0 && (col == 2 || col == 3)) {
                    DefaultTableModel modelo = (DefaultTableModel) tblAsistencia.getModel();
                    Boolean valor = (Boolean) modelo.getValueAt(row, col);

                    if (Boolean.TRUE.equals(valor)) {
                        int columnaContraria = (col == 2) ? 3 : 2;
                        if (Boolean.TRUE.equals(modelo.getValueAt(row, columnaContraria))) {
                            modelo.setValueAt(false, row, columnaContraria);
                        }
                    } else if (Boolean.FALSE.equals(valor) && col == 3) {
                        Object[] fila = new Object[]{
                            modelo.getValueAt(row, 0),
                            modelo.getValueAt(row, 1),
                            modelo.getValueAt(row, 2),
                            modelo.getValueAt(row, 3),
                            modelo.getValueAt(row, 4)};
                        controladorSesion.desmarcarAusente(fila);
                        modelo.setValueAt(fila[2], row, 2);
                        modelo.setValueAt(fila[4], row, 4);
                    }
                }
            }
        });
    }
   

    private void aplicarPaleta() {
        getContentPane().setBackground(PaletaColores.FONDO_SUAVE);

        // Títulos y etiquetas
        jLabel1.setForeground(PaletaColores.YALE_BLUE);
        jLabel2.setForeground(PaletaColores.CHARCOAL_BROWN);

        // Campo de fecha
        txtFecha.setBackground(Color.WHITE);
        txtFecha.setForeground(PaletaColores.CHARCOAL_BROWN);
        jScrollPane2.setBorder(javax.swing.BorderFactory.createLineBorder(PaletaColores.PALE_OAK, 1));

        // Botones
        PaletaColores.estilizarBotonSecundario(btnCargarEstudiantes);
        PaletaColores.estilizarBotonPrimario(btnGuardarAsistencia);
        PaletaColores.estilizarBotonAuxiliar(btnMarcarTodos);
        PaletaColores.estilizarBotonSalir(btnVolver);
    }

    private void configurarEstiloTabla() {
        PaletaColores.estilizarTabla(tblAsistencia);
    }

    private void configurarGuia() {
        javax.swing.JLabel lblGuia = new javax.swing.JLabel(
            "<html>Indique la fecha y presione <b>Cargar Lista</b>; luego marque Presente/Ausente y presione <b>Guardar Asistencia</b>.</html>"
        );
        PaletaColores.estilizarBarraGuia(lblGuia);
        lblGuia.setPreferredSize(new java.awt.Dimension(555, 45)); 

        txtFecha.setToolTipText("Ingrese o verifique la fecha de la sesión en formato AAAA-MM-DD");
        btnCargarEstudiantes.setToolTipText("Carga la lista de estudiantes o recupera la asistencia guardada de esa fecha");
        btnMarcarTodos.setToolTipText("Marca automáticamente a todos los estudiantes de la tabla como presentes");
        btnGuardarAsistencia.setToolTipText("Guarda el registro de asistencia y observaciones");
        btnVolver.setToolTipText("Cierra esta ventana y regresa al menú principal");

        java.awt.Container anterior = getContentPane();
        anterior.setBackground(PaletaColores.FONDO_SUAVE);
        anterior.setPreferredSize(new java.awt.Dimension(555, 405)); 

        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.BorderLayout());
        panel.setBackground(PaletaColores.FONDO_SUAVE);
        panel.add(lblGuia, java.awt.BorderLayout.NORTH);
        panel.add(anterior, java.awt.BorderLayout.CENTER);
        
        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }
    
    public void cargarEstudiantesEnTabla() {
    boolean hayFilasCargadas = false;

    try {
        String fechaTexto = txtFecha.getText();
        boolean yaExisteSesion = controladorSesion.existeSesionFecha(fechaTexto);
        if (yaExisteSesion) {
            JOptionPane.showMessageDialog(
                this,
                "Advertencia: Ya existe una sesión de asistencia registrada para la fecha " + fechaTexto + ".\nSe cargarán los datos guardados de ese archivo.",
                "Sesión existente",
                JOptionPane.WARNING_MESSAGE
            );
        }

        List<Object[]> filas = controladorSesion.cargarListaPresentes(fechaTexto);
        DefaultTableModel modeloTabla = (DefaultTableModel) tblAsistencia.getModel();
        modeloTabla.setRowCount(0);
        for (Object[] fila : filas) {
            modeloTabla.addRow(fila);
        }

        if (filas.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "No hay estudiantes registrados para cargar.",
                "Lista vacía",
                JOptionPane.INFORMATION_MESSAGE
            );
        }

        hayFilasCargadas = modeloTabla.getRowCount() > 0;
    } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(
            this,
            ex.getMessage(),
            "Fecha inválida",
            JOptionPane.WARNING_MESSAGE
        );
    } finally {
        btnMarcarTodos.setEnabled(hayFilasCargadas);
    }
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btnCargarEstudiantes = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblAsistencia = new javax.swing.JTable();
        btnGuardarAsistencia = new javax.swing.JButton();
        btnMarcarTodos = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtFecha = new javax.swing.JTextPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 51, 102));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Registro de Asistencia");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Fecha (AAAA-MM-DD): ");

        btnCargarEstudiantes.setBackground(new java.awt.Color(0, 153, 153));
        btnCargarEstudiantes.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCargarEstudiantes.setForeground(new java.awt.Color(255, 255, 255));
        btnCargarEstudiantes.setText("Cargar Lista");
        btnCargarEstudiantes.addActionListener(this::btnCargarEstudiantesActionPerformed);

        jScrollPane1.setBackground(new java.awt.Color(255, 255, 255));

        tblAsistencia.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cédula", "Estudiante", "Presente", "Ausente", "Observación"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class, java.lang.Boolean.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, true, true, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblAsistencia.setToolTipText("");
        tblAsistencia.setGridColor(new java.awt.Color(226, 232, 240));
        tblAsistencia.setRowHeight(26);
        tblAsistencia.setShowHorizontalLines(true);
        tblAsistencia.setShowVerticalLines(true);
        jScrollPane1.setViewportView(tblAsistencia);

        btnGuardarAsistencia.setBackground(new java.awt.Color(0, 102, 255));
        btnGuardarAsistencia.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardarAsistencia.setText("Guardar Asistencia");
        btnGuardarAsistencia.addActionListener(this::btnGuardarAsistenciaActionPerformed);

        btnMarcarTodos.setBackground(new java.awt.Color(102, 102, 102));
        btnMarcarTodos.setForeground(new java.awt.Color(255, 255, 255));
        btnMarcarTodos.setText("Marcar Todos");
        btnMarcarTodos.addActionListener(this::btnMarcarTodosActionPerformed);

        btnVolver.setBackground(new java.awt.Color(204, 0, 51));
        btnVolver.setForeground(new java.awt.Color(255, 255, 255));
        btnVolver.setText("Volver");
        btnVolver.addActionListener(this::btnVolverActionPerformed);

        jScrollPane2.setViewportView(txtFecha);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel2)
                                        .addGap(18, 18, 18)
                                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(18, 18, 18)
                                .addComponent(btnCargarEstudiantes, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(btnMarcarTodos)
                                .addGap(18, 18, 18)
                                .addComponent(btnGuardarAsistencia)
                                .addGap(18, 18, 18)
                                .addComponent(btnVolver))))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 509, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(28, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(12, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCargarEstudiantes, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                .addGap(14, 14, 14)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 242, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarAsistencia, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnMarcarTodos, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCargarEstudiantesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarEstudiantesActionPerformed
        cargarEstudiantesEnTabla();
    }//GEN-LAST:event_btnCargarEstudiantesActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    private void btnMarcarTodosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarcarTodosActionPerformed
        DefaultTableModel modeloTabla = (DefaultTableModel) tblAsistencia.getModel();
        for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
            Object[] registro = new Object[]{
                modeloTabla.getValueAt(fila, 0),
                modeloTabla.getValueAt(fila, 1),
                modeloTabla.getValueAt(fila, 2),
                modeloTabla.getValueAt(fila, 3),
                modeloTabla.getValueAt(fila, 4)
            };
            controladorSesion.desmarcarAusente(registro);
            modeloTabla.setValueAt(registro[2], fila, 2);
            modeloTabla.setValueAt(registro[3], fila, 3);
            modeloTabla.setValueAt(registro[4], fila, 4);
        }
    }//GEN-LAST:event_btnMarcarTodosActionPerformed

    private void btnGuardarAsistenciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarAsistenciaActionPerformed
    String fecha = txtFecha.getText().trim();
       if (fecha.isEmpty()){
           JOptionPane.showMessageDialog(
               this, 
               "Por favor ingrese una fecha válida (AAAA-MM-DD).", 
               "Validación", 
               JOptionPane.WARNING_MESSAGE
           );
           return;
       }
       DefaultTableModel modeloTabla = (DefaultTableModel) tblAsistencia.getModel();
       if (modeloTabla.getRowCount() == 0){
           JOptionPane.showMessageDialog(
               this, 
               "Primero cargue la lista de estudiantes.", 
               "Tabla vacía", 
               JOptionPane.WARNING_MESSAGE
           );
           return;
       }
       try{
           if (controladorSesion.existeSesionFecha(fecha)){
               int opcion = JOptionPane.showConfirmDialog(
                   this,
                   "Advertencia: Ya existe un archivo de asistencia registrado para la fecha " + fecha + ".\n¿Desea sobrescribir los datos existentes?",
                   "Fecha ya registrada",
                   JOptionPane.YES_NO_OPTION,
                   JOptionPane.WARNING_MESSAGE
               );
               if (opcion != JOptionPane.YES_OPTION){
                   return;
               }
           }
           List<Object[]> datosTabla = new ArrayList<>();
           for (int i = 0; i < modeloTabla.getRowCount(); i++) {
               Object[] fila = new Object[] {
                   modeloTabla.getValueAt(i, 0), //Cédula
                   modeloTabla.getValueAt(i, 1), //Estudiante
                   modeloTabla.getValueAt(i, 2), //Presente (Boolean)
                   modeloTabla.getValueAt(i, 3), //Ausente (Boolean)
                   modeloTabla.getValueAt(i, 4)  //Observación
               };
               datosTabla.add(fila);
           }

           controladorSesion.guardarAsistencia(fecha, datosTabla);

           JOptionPane.showMessageDialog(
               this, 
               "¡Archivo CSV de asistencia generado con éxito para la fecha " + fecha + "!", 
               "Registro Exitoso", 
               JOptionPane.INFORMATION_MESSAGE
           );

       } catch (Exception ex) {
           JOptionPane.showMessageDialog(
               this, 
               "Error al generar el CSV: " + ex.getMessage(), 
               "Error", 
               JOptionPane.ERROR_MESSAGE
           );
       }
    }//GEN-LAST:event_btnGuardarAsistenciaActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new vistaRegistroAsistencia().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCargarEstudiantes;
    private javax.swing.JButton btnGuardarAsistencia;
    private javax.swing.JButton btnMarcarTodos;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblAsistencia;
    private javax.swing.JTextPane txtFecha;
    // End of variables declaration//GEN-END:variables
}
