package editor.ui;

import javax.swing.*;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.text.AttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BarraHerramientas extends JToolBar implements ActionListener, CaretListener {
    private static final Integer[] TAMANOS = {8, 9, 10, 11, 12, 14, 16, 18, 20, 24, 28, 32, 36, 48, 72};

    private JTextPane texto;
    private JComboBox<String> cmbFuente;
    private JComboBox<Integer> cmbTamano;
    private JButton btnColor;
    private JToggleButton btnNegrita, btnCursiva, btnSubrayado, btnTachado;
    private boolean actualizando;

    public BarraHerramientas(JTextPane texto) {
        this.texto = texto;
        setFloatable(false);

        String[] fuentes = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        cmbFuente = new JComboBox<String>(fuentes);
        cmbFuente.setMaximumSize(new Dimension(200, 30));
        cmbTamano = new JComboBox<Integer>(TAMANOS);
        cmbTamano.setEditable(true);
        cmbTamano.setMaximumSize(new Dimension(70, 30));

        btnNegrita = crearBoton("N", Font.BOLD, "Negrita");
        btnCursiva = crearBoton("K", Font.ITALIC, "Cursiva");
        btnSubrayado = crearBoton("S", Font.PLAIN, "Subrayado");
        btnTachado = crearBoton("T", Font.PLAIN, "Tachado");
        btnColor = new JButton("A");
        btnColor.setFont(btnColor.getFont().deriveFont(Font.BOLD, 14f));
        btnColor.setToolTipText("Color de fuente");
        btnColor.setFocusable(false);

        add(cmbFuente);
        addSeparator();
        add(cmbTamano);
        addSeparator();
        add(btnNegrita);
        add(btnCursiva);
        add(btnSubrayado);
        add(btnTachado);
        addSeparator();
        add(btnColor);

        cmbFuente.addActionListener(this);
        cmbTamano.addActionListener(this);
        btnNegrita.addActionListener(this);
        btnCursiva.addActionListener(this);
        btnSubrayado.addActionListener(this);
        btnTachado.addActionListener(this);
        btnColor.addActionListener(this);
        texto.addCaretListener(this);
    }

    private JToggleButton crearBoton(String letra, int estilo, String ayuda) {
        JToggleButton boton = new JToggleButton(letra);
        boton.setFont(boton.getFont().deriveFont(estilo, 14f));
        boton.setToolTipText(ayuda);
        boton.setFocusable(false);
        return boton;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (actualizando)
            return;
        SimpleAttributeSet attr = new SimpleAttributeSet();
        Object origen = e.getSource();

        if (origen == cmbFuente) {
            StyleConstants.setFontFamily(attr, (String) cmbFuente.getSelectedItem());
        } else if (origen == cmbTamano) {
            int tamano;
            try {
                tamano = Integer.parseInt(cmbTamano.getSelectedItem().toString().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El tamaño debe ser un número entero.", "Error", JOptionPane.ERROR_MESSAGE);
                actualizar();
                return;
            }
            if (tamano < 8 || tamano > 72) {
                JOptionPane.showMessageDialog(this, "El tamaño debe estar entre 8 y 72.", "Error", JOptionPane.ERROR_MESSAGE);
                actualizar();
                return;
            }
            StyleConstants.setFontSize(attr, tamano);
        } else if (origen == btnNegrita) {
            StyleConstants.setBold(attr, btnNegrita.isSelected());
        } else if (origen == btnCursiva) {
            StyleConstants.setItalic(attr, btnCursiva.isSelected());
        } else if (origen == btnSubrayado) {
            StyleConstants.setUnderline(attr, btnSubrayado.isSelected());
        } else if (origen == btnTachado) {
            StyleConstants.setStrikeThrough(attr, btnTachado.isSelected());
        } else if (origen == btnColor) {
            Color color = JColorChooser.showDialog(this, "Color de fuente", btnColor.getForeground());
            if (color == null)
                return;
            StyleConstants.setForeground(attr, color);
            btnColor.setForeground(color);
        }

        texto.setCharacterAttributes(attr, false);
        texto.requestFocusInWindow();
    }

    @Override
    public void caretUpdate(CaretEvent e) {
        actualizar();
    }

    public void actualizar() {
        AttributeSet attr = atributosEnCursor();
        actualizando = true;
        cmbFuente.setSelectedItem(StyleConstants.getFontFamily(attr));
        cmbTamano.setSelectedItem(StyleConstants.getFontSize(attr));
        btnNegrita.setSelected(StyleConstants.isBold(attr));
        btnCursiva.setSelected(StyleConstants.isItalic(attr));
        btnSubrayado.setSelected(StyleConstants.isUnderline(attr));
        btnTachado.setSelected(StyleConstants.isStrikeThrough(attr));
        btnColor.setForeground(StyleConstants.getForeground(attr));
        actualizando = false;
    }

    private AttributeSet atributosEnCursor() {
        StyledDocument doc = texto.getStyledDocument();
        int inicio = Math.min(texto.getSelectionStart(), texto.getSelectionEnd());
        int fin = Math.max(texto.getSelectionStart(), texto.getSelectionEnd());
        if (fin > inicio)
            return doc.getCharacterElement(inicio).getAttributes();
        if (inicio > 0)
            return doc.getCharacterElement(inicio - 1).getAttributes();
        return texto.getInputAttributes();
    }
}