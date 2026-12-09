
package vista;

import controlador.ControladorEstudiante;


public class vistaRegistroEstudiantes extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger 
            = java.util.logging.Logger.getLogger(vistaRegistroEstudiantes.class.getName());

    private final ControladorEstudiante controlador;
    public vistaRegistroEstudiantes(){
        this(new ControladorEstudiante());
        this.controlador.cargarDatosIniciales(
            new lectura.LectoresCsv.LectorEstudiantesCsv(java.nio.file.Path.of("estudiantes.csv"))
        );
        actualizarTabla();
    }
    
    
    public void actualizarTabla() {
        javax.swing.table.DefaultTableModel modeloTabla = 
            (javax.swing.table.DefaultTableModel) tblEstudiantes.getModel();
        modeloTabla.setRowCount(0); 

        for (modelo.Estudiante est : controlador.ordenPorApellido()) {
            modeloTabla.addRow(new Object[]{
                est.cedula(),
                est.nombres(),
                est.apellidos(),
                est.correo()
            });
        }
    }
    
    public vistaRegistroEstudiantes(ControladorEstudiante controlador) {
        this.controlador = controlador;
        initComponents();
        aplicarPaleta();
        btnEditar.setEnabled(false);
        
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        btnVolver.addActionListener(e -> this.dispose());
        this.getContentPane().setBackground(java.awt.Color.WHITE);
        this.setLocationRelativeTo(null);
        tblEstudiantes.setFillsViewportHeight(true); 
        tblEstudiantes.getTableHeader().setBackground(new java.awt.Color(30, 41, 59)); 
        tblEstudiantes.getTableHeader().setForeground(java.awt.Color.WHITE); 
        tblEstudiantes.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        
        tblEstudiantes.getSelectionModel().addListSelectionListener(e -> {
    if (!e.getValueIsAdjusting()) {
        btnEditar.setEnabled(tblEstudiantes.getSelectedRow() != -1);
    }
        
        });
        configurarGuia();
        PaletaColores.estilizarTabla(tblEstudiantes);
        actualizarTabla();
    }
    
    private void aplicarPaleta() {
        getContentPane().setBackground(PaletaColores.FONDO_SUAVE);

        // Título y etiquetas de campos
        jLabel3.setForeground(PaletaColores.YALE_BLUE);
        jLabel1.setForeground(PaletaColores.CHARCOAL_BROWN);
        jLabel2.setForeground(PaletaColores.CHARCOAL_BROWN);
        jLabel4.setForeground(PaletaColores.CHARCOAL_BROWN);
        jLabel5.setForeground(PaletaColores.CHARCOAL_BROWN);

        // Bordes de los campos de texto
        javax.swing.border.Border bordeCampo = javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(PaletaColores.PALE_OAK, 1),
            javax.swing.BorderFactory.createEmptyBorder(3, 6, 3, 6)
        );
        txtCedula.setBorder(bordeCampo);
        txtNombres.setBorder(bordeCampo);
        txtApellidos.setBorder(bordeCampo);
        txtCorreo.setBorder(bordeCampo);

        // Botones (sin brillo plástico y con jerarquía de color)
        PaletaColores.estilizarBotonPrimario(btnGuardar);
        PaletaColores.estilizarBotonSecundario(btnEditar);
        PaletaColores.estilizarBotonAuxiliar(btnLimpiar);
        PaletaColores.estilizarBotonSalir(btnVolver);
    }

    private void configurarGuia() {
        javax.swing.JLabel lblGuia = new javax.swing.JLabel(
            "<html>Para registrar: complete todos los campos y presione <b>Guardar</b>. &nbsp;|&nbsp; Para editar: seleccione una fila de la tabla, modifique los datos y presione <b>Editar</b>.</html>"
        );
        PaletaColores.estilizarBarraGuia(lblGuia);
        lblGuia.setPreferredSize(new java.awt.Dimension(945, 36));

        txtCedula.setToolTipText("Ingrese los 10 dígitos numéricos de la cédula (no se puede modificar al editar)");
        txtNombres.setToolTipText("Ingrese los nombres completos del estudiante");
        txtApellidos.setToolTipText("Ingrese los apellidos completos del estudiante");
        txtCorreo.setToolTipText("Ingrese un correo válido con @ y dominio (ej. nombre@epn.edu.ec)");
        btnEditar.setToolTipText("Actualiza los datos del estudiante seleccionado en la tabla");
        btnLimpiar.setToolTipText("Limpia el formulario y habilita el ingreso de un nuevo registro");
        btnVolver.setToolTipText("Cierra esta ventana y regresa al menú principal");

        java.awt.Container anterior = getContentPane();
        anterior.setBackground(PaletaColores.FONDO_SUAVE);
        anterior.setPreferredSize(new java.awt.Dimension(945, 355));

        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.BorderLayout());
        panel.setBackground(PaletaColores.FONDO_SUAVE);
        panel.add(lblGuia, java.awt.BorderLayout.NORTH);
        panel.add(anterior, java.awt.BorderLayout.CENTER);

        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jFrame1 = new javax.swing.JFrame();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txtNombres1 = new javax.swing.JTextField();
        txtCedula1 = new javax.swing.JTextField();
        txtCorreo1 = new javax.swing.JTextField();
        txtApellidos1 = new javax.swing.JTextField();
        btnGuardar1 = new javax.swing.JButton();
        btnEditar1 = new javax.swing.JButton();
        btnLimpiar1 = new javax.swing.JButton();
        btnVolver1 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblEstudiantes1 = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtNombres = new javax.swing.JTextField();
        txtCedula = new javax.swing.JTextField();
        txtCorreo = new javax.swing.JTextField();
        txtApellidos = new javax.swing.JTextField();
        btnGuardar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblEstudiantes = new javax.swing.JTable();

        jFrame1.setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel6.setText("Apellidos:");

        jLabel7.setText("Cédula:");

        jLabel8.setText("Registro de Estudiantes");

        jLabel9.setText("Correo:");

        jLabel10.setText("Nombres:");

        txtCorreo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCorreo1ActionPerformed(evt);
            }
        });

        btnGuardar1.setText("Guardar");
        btnGuardar1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardar1ActionPerformed(evt);
            }
        });

        btnEditar1.setText("Editar");

        btnLimpiar1.setText("Limpiar");

        btnVolver1.setText("Volver");

        tblEstudiantes1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Cédula", "Nombres", "Apellidos", "Correo"
            }
        ));
        jScrollPane2.setViewportView(tblEstudiantes1);

        javax.swing.GroupLayout jFrame1Layout = new javax.swing.GroupLayout(jFrame1.getContentPane());
        jFrame1.getContentPane().setLayout(jFrame1Layout);
        jFrame1Layout.setHorizontalGroup(
            jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jFrame1Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jFrame1Layout.createSequentialGroup()
                        .addGroup(jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jFrame1Layout.createSequentialGroup()
                                    .addGroup(jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addGroup(jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(txtCorreo1)
                                        .addComponent(txtNombres1)
                                        .addComponent(txtCedula1, javax.swing.GroupLayout.DEFAULT_SIZE, 223, Short.MAX_VALUE)))
                                .addGroup(jFrame1Layout.createSequentialGroup()
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtApellidos1)))
                            .addGroup(jFrame1Layout.createSequentialGroup()
                                .addComponent(btnGuardar1)
                                .addGap(23, 23, 23)
                                .addComponent(btnEditar1)
                                .addGap(31, 31, 31)
                                .addComponent(btnLimpiar1)
                                .addGap(28, 28, 28)
                                .addComponent(btnVolver1)))
                        .addGap(32, 32, 32)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 494, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        jFrame1Layout.setVerticalGroup(
            jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jFrame1Layout.createSequentialGroup()
                .addGroup(jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jFrame1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(31, 31, 31)
                        .addGroup(jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCedula1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNombres1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtApellidos1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCorreo1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(37, 37, 37)
                        .addGroup(jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnGuardar1)
                            .addComponent(btnEditar1)
                            .addComponent(btnLimpiar1)
                            .addComponent(btnVolver1)))
                    .addGroup(jFrame1Layout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(29, Short.MAX_VALUE))
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Apellidos:");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Cédula:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 51, 102));
        jLabel3.setText("Registro de Estudiantes");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("Correo:");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Nombres:");

        txtCorreo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCorreoActionPerformed(evt);
            }
        });

        btnGuardar.setBackground(new java.awt.Color(37, 99, 235));
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnEditar.setBackground(new java.awt.Color(13, 148, 136));
        btnEditar.setForeground(new java.awt.Color(255, 255, 255));
        btnEditar.setText("Editar");
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });

        btnLimpiar.setBackground(new java.awt.Color(100, 116, 139));
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        btnVolver.setBackground(new java.awt.Color(225, 29, 72));
        btnVolver.setForeground(new java.awt.Color(255, 255, 255));
        btnVolver.setText("Volver");

        tblEstudiantes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cédula", "Nombres", "Apellidos", "Correo"
            }
        ));
        tblEstudiantes.setGridColor(new java.awt.Color(226, 232, 240));
        tblEstudiantes.setRowHeight(26);
        tblEstudiantes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblEstudiantesMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblEstudiantes);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 332, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(txtCorreo)
                                        .addComponent(txtNombres)
                                        .addComponent(txtCedula, javax.swing.GroupLayout.DEFAULT_SIZE, 223, Short.MAX_VALUE)))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtApellidos)))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnGuardar)
                                .addGap(23, 23, 23)
                                .addComponent(btnEditar)
                                .addGap(31, 31, 31)
                                .addComponent(btnLimpiar)
                                .addGap(28, 28, 28)
                                .addComponent(btnVolver)))
                        .addGap(32, 32, 32)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 494, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(31, 31, 31)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCedula, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNombres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtApellidos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(37, 37, 37)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnGuardar)
                            .addComponent(btnEditar)
                            .addComponent(btnLimpiar)
                            .addComponent(btnVolver)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(29, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
    // 1. Validar que ninguno de los campos esté vacío
    if (txtCedula.getText().trim().isEmpty() || 
        txtNombres.getText().trim().isEmpty() || 
        txtApellidos.getText().trim().isEmpty() || 
        txtCorreo.getText().trim().isEmpty()) {
        
    // Detiene el proceso si falta algún campo  
        javax.swing.JOptionPane.showMessageDialog(this, 
            "Error: Hay campos vacíos. Por favor, complete todos los datos.", 
            "Campos obligatorios", 
            javax.swing.JOptionPane.WARNING_MESSAGE);
        return; 
    }
    
    String cedula = txtCedula.getText().trim();
    String nombres = txtNombres.getText().trim();
    String apellidos = txtApellidos.getText().trim();
    String correo = txtCorreo.getText().trim();
    
    // 2. Validar que la cédula tenga exactamente 10 dígitos numéricos 
        if (!controlador.esCedulaValida(cedula)) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Error: La cédula debe tener exactamente 10 dígitos numéricos.", 
                "Cédula inválida", 
                javax.swing.JOptionPane.WARNING_MESSAGE);
            txtCedula.requestFocus();
            return;
        }
        
    // 3. Validar formato de correo institucional (@epn.edu.ec)
        if (!controlador.esCorreoValido(correo)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error: El correo debe tener el formato nombre@epn.edu.ec.",
                "Correo inválido",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            txtCorreo.requestFocus();
            return;
        }
        
    // 4. Validar que la cédula no exista previamente 
        if (controlador.existeCedula(cedula)) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Error: Ya existe un estudiante registrado con la cédula " + cedula + ".", 
                "Cédula duplicada", 
                javax.swing.JOptionPane.WARNING_MESSAGE);
            txtCedula.requestFocus();
            return;
        } 
        
    // 5. Si la cédula NO existe, se guarda como registro nuevo
    controlador.agregarEstudiante(new modelo.Estudiante(cedula, nombres, apellidos, correo));
    actualizarTabla();
    
    javax.swing.JOptionPane.showMessageDialog(this, 
        "¡Estudiante guardado con éxito en el archivo!", 
        "Operación exitosa", 
        javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void txtCorreoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCorreoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCorreoActionPerformed

    private void txtCorreo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCorreo1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCorreo1ActionPerformed

    private void btnGuardar1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardar1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnGuardar1ActionPerformed

    private void tblEstudiantesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblEstudiantesMouseClicked
        int filaSeleccionada = tblEstudiantes.getSelectedRow();
        if (filaSeleccionada >= 0){
            txtCedula.setText(tblEstudiantes.getValueAt(filaSeleccionada, 0).toString());
            txtNombres.setText(tblEstudiantes.getValueAt(filaSeleccionada, 1).toString());
            txtApellidos.setText(tblEstudiantes.getValueAt(filaSeleccionada, 2).toString());
            txtCorreo.setText(tblEstudiantes.getValueAt(filaSeleccionada, 3).toString());
            txtCedula.setEditable(false);
            txtCedula.setBackground(PaletaColores.ALMOND_SILK);
        }
    }//GEN-LAST:event_tblEstudiantesMouseClicked

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        if (txtCedula.isEditable()) {
    javax.swing.JOptionPane.showMessageDialog(this,
        "Seleccione primero un estudiante de la tabla para editar.",
        "Ningún estudiante seleccionado",
        javax.swing.JOptionPane.WARNING_MESSAGE);
    return;
        }
        
        String cedula = txtCedula.getText().trim();
        String nombres = txtNombres.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String correo = txtCorreo.getText().trim();
        
        if(nombres.equals("") || apellidos.equals("") || correo.equals("")) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Error: No puede dejar nombres, apellidos o correo vacíos.",
                    "Campos obligatorios",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!controlador.esCorreoValido(correo)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error: El correo debe tener el formato nombre@epn.edu.ec.",
                "Correo inválido",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            txtCorreo.requestFocus();
            return;
        }
        
        boolean actualizado = controlador.actualizarEstudiante(cedula, nombres, apellidos, correo);
        if (actualizado) {
            actualizarTabla();
            limpiarCampos();
            javax.swing.JOptionPane.showMessageDialog(this,
                "Estudiante actualizado correctamente y guardado en el archivo.",
                "   Actualizacion exitosa",
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
        } else {
            javax.swing.JOptionPane.showMessageDialog(this,
                "No se encontró el estudiante con cédula " + cedula + ".",
                "Error al actualizar",
                javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarCampos();
    }//GEN-LAST:event_btnLimpiarActionPerformed
    private void limpiarCampos() {
        txtCedula.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        txtCorreo.setText("");
        txtCedula.setEditable(true);
        txtCedula.setBackground(java.awt.Color.WHITE);
        tblEstudiantes.clearSelection();
        txtCedula.requestFocus();
    }
    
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
        java.awt.EventQueue.invokeLater(() -> new vistaRegistroEstudiantes().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEditar1;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnGuardar1;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnLimpiar1;
    private javax.swing.JButton btnVolver;
    private javax.swing.JButton btnVolver1;
    private javax.swing.JFrame jFrame1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblEstudiantes;
    private javax.swing.JTable tblEstudiantes1;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtApellidos1;
    private javax.swing.JTextField txtCedula;
    private javax.swing.JTextField txtCedula1;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtCorreo1;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtNombres1;
    // End of variables declaration//GEN-END:variables
}
