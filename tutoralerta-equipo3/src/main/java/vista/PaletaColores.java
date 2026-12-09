package vista;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;

public class PaletaColores {

    // Colores principales
    public static final Color CHARCOAL_BROWN = new Color(31, 39, 27);    // #1F271B
    public static final Color YALE_BLUE      = new Color(11, 79, 108);   // #0B4F6C
    public static final Color BALTIC_BLUE    = new Color(20, 92, 158);   // #145C9E
    public static final Color PALE_OAK       = new Color(203, 185, 168); // #CBB9A8
    public static final Color ALMOND_SILK    = new Color(220, 199, 190); // #DCC7BE

    // Colores complementarios
    public static final Color FONDO_SUAVE    = new Color(248, 245, 242); // Blanco cálido
    public static final Color TEXTO_SUBTIL   = new Color(85, 92, 82);    // Gris verdoso suave
    public static final Color TEXTO_CLARO    = Color.WHITE;

 

    public static void estilizarBotonPrimario(JButton boton) {
        aplicarEstiloBoton(boton, BALTIC_BLUE, TEXTO_CLARO);
    }

    public static void estilizarBotonSecundario(JButton boton) {
        aplicarEstiloBoton(boton, YALE_BLUE, TEXTO_CLARO);
    }

    public static void estilizarBotonAuxiliar(JButton boton) {
        aplicarEstiloBoton(boton, PALE_OAK, CHARCOAL_BROWN);
    }

    public static void estilizarBotonSalir(JButton boton) {
        aplicarEstiloBoton(boton, CHARCOAL_BROWN, ALMOND_SILK);
    }

    private static void aplicarEstiloBoton(JButton boton, Color fondo, Color texto) {
        boton.setBackground(fondo);
        boton.setForeground(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setContentAreaFilled(false);
        boton.setOpaque(true);
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFillsViewportHeight(true);
        tabla.setRowHeight(26);
        tabla.setForeground(CHARCOAL_BROWN);
        tabla.setGridColor(PALE_OAK);
        tabla.setSelectionBackground(ALMOND_SILK);
        tabla.setSelectionForeground(CHARCOAL_BROWN);

        javax.swing.table.DefaultTableCellRenderer headerRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setBackground(YALE_BLUE);
                l.setForeground(TEXTO_CLARO);
                l.setFont(new Font("Segoe UI", Font.BOLD, 13));
                l.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                l.setOpaque(true);
                return l;
            }
        };

        tabla.getTableHeader().setDefaultRenderer(headerRenderer);
        for (int i = 0; i < tabla.getColumnModel().getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        tabla.getTableHeader().repaint();
    }

    public static void estilizarBarraGuia(JLabel lblGuia) {
        lblGuia.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblGuia.setForeground(CHARCOAL_BROWN);
        lblGuia.setOpaque(true);
        lblGuia.setBackground(ALMOND_SILK);
        lblGuia.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, PALE_OAK),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }
}