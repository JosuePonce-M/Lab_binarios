package editor.ui;

import editor.io.EdtException;
import editor.io.LectorMetadatos;
import editor.model.DocumentoEdt;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PropiedadesD extends JDialog implements ActionListener {

    public PropiedadesD(JFrame padre, File archivo) throws EdtException {
        super(padre, "Propiedades", true);
        DocumentoEdt meta = new LectorMetadatos().leer(archivo);
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

        JPanel datos = new JPanel(new GridLayout(6, 2, 10, 8));
        datos.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        agregar(datos, "Archivo:", archivo.getName());
        agregar(datos, "Tamaño:", archivo.length() + " bytes");
        agregar(datos, "Título:", meta.getTitulo());
        agregar(datos, "Autor:", meta.getAutor());
        agregar(datos, "Creado:", formato.format(new Date(meta.getFechaCreacion())));
        agregar(datos, "Modificado:", formato.format(new Date(meta.getFechaModificacion())));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(this);
        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        abajo.add(btnCerrar);

        setLayout(new BorderLayout());
        add(datos, BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(padre);
    }

    private void agregar(JPanel panel, String etiqueta, String valor) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
        panel.add(lbl);
        panel.add(new JLabel(valor));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        dispose();
    }


}
