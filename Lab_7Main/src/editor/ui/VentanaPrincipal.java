package editor.ui;

import editor.io.ArchivoCorruptoException;
import editor.io.ConstantesEdt;
import editor.io.EdtException;
import editor.io.EdtReader;
import editor.io.EdtWriter;
import editor.model.DocumentoEdt;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class VentanaPrincipal extends JFrame implements ActionListener, DocumentListener {
    private JTextPane texto;
    private BarraHerramientas barra;
    private JLabel lblEstado;
    private JMenuItem itemNuevo, itemAbrir, itemGuardar, itemGuardarComo, itemSalir;
    private JMenuItem itemImportarTxt, itemExportarTxt, itemPropiedades;

    private File archivoActual;
    private DocumentoEdt metadatos; //autor, título y fecha de creación del documento abierto
    private boolean modificado;

    public VentanaPrincipal() {
        setTitle("Editor EDT");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        texto = new JTextPane();
        texto.setMargin(new Insets(20, 30, 20, 30));
        //El JTextPane copia su fuente al estilo base del documento: se fija Arial 12 para que el texto nuevo empiece así
        texto.setFont(new Font(AdaptadorDocumento.FUENTE_INICIAL, Font.PLAIN, AdaptadorDocumento.TAMANO_INICIAL));
        barra = new BarraHerramientas(texto);
        lblEstado = new JLabel();
        lblEstado.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        setJMenuBar(crearMenu());
        add(barra, BorderLayout.NORTH);
        add(new JScrollPane(texto), BorderLayout.CENTER);
        add(lblEstado, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        cargarEnEditor(AdaptadorDocumento.nuevoDocumento(), null, new DocumentoEdt());
    }

    private JMenuBar crearMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menuArchivo = new JMenu("Archivo");
        itemNuevo = crearItem("Nuevo", KeyEvent.VK_N);
        itemAbrir = crearItem("Abrir...", KeyEvent.VK_O);
        itemGuardar = crearItem("Guardar", KeyEvent.VK_S);
        itemGuardarComo = crearItem("Guardar como...", 0);
        itemSalir = crearItem("Salir", 0);
        itemImportarTxt = crearItem("Importar TXT...", 0);
        itemExportarTxt = crearItem("Exportar TXT...", 0);
        itemPropiedades = crearItem("Propiedades", 0);
        menuArchivo.add(itemNuevo);
        menuArchivo.add(itemAbrir);
        menuArchivo.addSeparator();
        menuArchivo.add(itemGuardar);
        menuArchivo.add(itemGuardarComo);
        menuArchivo.addSeparator();
        menuArchivo.add(itemImportarTxt);
        menuArchivo.add(itemExportarTxt);
        menuArchivo.addSeparator();
        menuArchivo.add(itemPropiedades);
        menuArchivo.addSeparator();
        menuArchivo.add(itemSalir);
        menuBar.add(menuArchivo);
        return menuBar;
    }

    private JMenuItem crearItem(String nombre, int tecla) {
        JMenuItem item = new JMenuItem(nombre);
        if (tecla != 0)
            item.setAccelerator(KeyStroke.getKeyStroke(tecla, KeyEvent.CTRL_DOWN_MASK));
        item.addActionListener(this);
        return item;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == itemNuevo)
            nuevo();
        else if (origen == itemAbrir)
            abrir();
        else if (origen == itemGuardar)
            guardar();
        else if (origen == itemGuardarComo)
            guardarComo();
        else if (origen == itemSalir)
            salir();
        else if (origen == itemImportarTxt)
            importarTxt();
        else if (origen == itemExportarTxt)
            exportarTxt();
        else if (origen == itemPropiedades)
            propiedades();
    }

    //Archivo
    private void nuevo() {
        if (!confirmarDescartar())
            return;
        cargarEnEditor(AdaptadorDocumento.nuevoDocumento(), null, new DocumentoEdt());
    }

    private void abrir() {
        if (!confirmarDescartar())
            return;
        JFileChooser selector = crearSelector();
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
            return;
        File archivo = selector.getSelectedFile();

        if (!archivo.exists()) {
            error("El archivo no existe:\n" + archivo.getName());
            return;
        }
        if (!archivo.getName().toLowerCase().endsWith(ConstantesEdt.EXTENSION)) {
            error("Solo se pueden abrir archivos " + ConstantesEdt.EXTENSION);
            return;
        }

        try {
            DocumentoEdt doc = new EdtReader().leer(archivo);
            cargarEnEditor(AdaptadorDocumento.aStyledDocument(doc), archivo, doc);
        } catch (ArchivoCorruptoException ex) {
            int r = JOptionPane.showConfirmDialog(this, ex.getMessage() + "\n¿Intentar recuperar solo el texto?",
                    "Archivo corrupto", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r == JOptionPane.YES_OPTION)
                recuperar(archivo);
        } catch (EdtException ex) {
            error(ex.getMessage());
        }
    }

    //Recuperación parcial: se carga como documento nuevo para no sobrescribir el archivo dañado
    private void recuperar(File archivo) {
        try {
            DocumentoEdt doc = new EdtReader().leerTextoParcial(archivo);
            cargarEnEditor(AdaptadorDocumento.aStyledDocument(doc), null, new DocumentoEdt());
            modificado = true;
            actualizarEstado();
        } catch (EdtException ex) {
            error("No se pudo recuperar el texto: " + ex.getMessage());
        }
    }

    private boolean guardar() {
        if (archivoActual == null)
            return guardarComo();
        return guardarEn(archivoActual);
    }

    private boolean guardarComo() {
        JFileChooser selector = crearSelector();
        if (archivoActual != null)
            selector.setSelectedFile(archivoActual);
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return false;
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(ConstantesEdt.EXTENSION))
            archivo = new File(archivo.getParentFile(), archivo.getName() + ConstantesEdt.EXTENSION);
        if (archivo.exists() && !archivo.equals(archivoActual)) {
            int r = JOptionPane.showConfirmDialog(this, archivo.getName() + " ya existe. ¿Reemplazarlo?",
                    "Guardar como", JOptionPane.YES_NO_OPTION);
            if (r != JOptionPane.YES_OPTION)
                return false;
        }
        return guardarEn(archivo);
    }

    private boolean guardarEn(File archivo) {
        DocumentoEdt doc = AdaptadorDocumento.aModelo(texto.getStyledDocument());
        if (metadatos.getAutor().isEmpty())
            metadatos.setAutor(System.getProperty("user.name"));
        if (metadatos.getTitulo().isEmpty())
            metadatos.setTitulo(archivo.getName().substring(0, archivo.getName().length() - ConstantesEdt.EXTENSION.length()));
        if (metadatos.getFechaCreacion() == 0)
            metadatos.setFechaCreacion(System.currentTimeMillis());
        doc.setAutor(metadatos.getAutor());
        doc.setTitulo(metadatos.getTitulo());
        doc.setFechaCreacion(metadatos.getFechaCreacion());

        try {
            EdtWriter.guardar(doc, archivo);
        } catch (EdtException ex) {
            error(ex.getMessage());
            return false;
        }
        archivoActual = archivo;
        modificado = false;
        actualizarEstado();
        return true;
    }

    private void salir() {
        if (!confirmarDescartar())
            return;
        dispose();
        System.exit(0);
    }

    //Devuelve false si el usuario cancela
    private boolean confirmarDescartar() {
        if (!modificado)
            return true;
        int r = JOptionPane.showConfirmDialog(this, "Hay cambios sin guardar. ¿Desea guardarlos?",
                "Cambios sin guardar", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION)
            return guardar();
        return r == JOptionPane.NO_OPTION;
    }

    private JFileChooser crearSelector() {
        JFileChooser selector = new JFileChooser(new File("muestras"));
        selector.setFileFilter(new FileNameExtensionFilter("Documentos EDT (*.edt)", "edt"));
        return selector;
    }

    //TXT y propiedades
    private void importarTxt() {
        if (!confirmarDescartar())
            return;
        JFileChooser selector = new JFileChooser(new File("muestras"));
        selector.setFileFilter(new FileNameExtensionFilter("Texto plano (*.txt)", "txt"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
            return;
        File archivo = selector.getSelectedFile();
        if (!archivo.exists()) {
            error("El archivo no existe:\n" + archivo.getName());
            return;
        }
        try {
            DocumentoEdt doc = new DocumentoEdt();
            doc.setTexto(new String(Files.readAllBytes(archivo.toPath()), StandardCharsets.UTF_8).replace("\r\n", "\n"));
            //Se carga como documento nuevo: al guardar se pide el nombre del .edt
            cargarEnEditor(AdaptadorDocumento.aStyledDocument(doc), null, new DocumentoEdt());
            modificado = true;
            actualizarEstado();
        } catch (IOException ex) {
            error("No se pudo leer el archivo: " + ex.getMessage());
        }
    }

    private void exportarTxt() {
        JFileChooser selector = new JFileChooser(new File("muestras"));
        selector.setFileFilter(new FileNameExtensionFilter("Texto plano (*.txt)", "txt"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".txt"))
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".txt");
        try {
            String contenido = AdaptadorDocumento.aModelo(texto.getStyledDocument()).getTexto();
            Files.write(archivo.toPath(), contenido.getBytes(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            error("No se pudo exportar: " + ex.getMessage());
            return;
        }

        String mensaje = "Exportado: " + archivo.getName() + " (" + archivo.length() + " bytes)";
        if (archivoActual != null && !modificado) {
            mensaje+="\n" + archivoActual.getName() + ": " + archivoActual.length() + " bytes"
                    + "\n\nEl .edt es más grande porque además del texto guarda la cabecera, el índice,"
                    + "\nlos metadatos, los estilos de cada fragmento, los párrafos y el CRC."
                    + "\nEl .txt solo guarda el texto y pierde todo el formato.";
        }
        JOptionPane.showMessageDialog(this, mensaje, "Exportar TXT", JOptionPane.INFORMATION_MESSAGE);
    }

    private void propiedades() {
        if (archivoActual == null) {
            error("Guarde el documento para ver sus propiedades.");
            return;
        }
        try {
            new PropiedadesD(this, archivoActual).setVisible(true);
        } catch (EdtException ex) {
            error(ex.getMessage());
        }
    }

    //Editor
    private void cargarEnEditor(StyledDocument sd, File archivo, DocumentoEdt meta) {
        texto.getStyledDocument().removeDocumentListener(this);
        texto.setStyledDocument(sd);
        sd.addDocumentListener(this);
        archivoActual = archivo;
        metadatos = meta;
        modificado = false;
        texto.setCaretPosition(0);
        barra.actualizar();
        actualizarEstado();
    }

    private void actualizarEstado() {
        String nombre = archivoActual == null ? "Sin título" : archivoActual.getName();
        if (modificado)
            nombre+=" *";
        lblEstado.setText(nombre);
        setTitle(nombre + " - Editor EDT");
    }

    private void marcarModificado() {
        if (!modificado) {
            modificado = true;
            actualizarEstado();
        }
    }

    @Override
    public void insertUpdate(DocumentEvent e) {
        marcarModificado();
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        marcarModificado();
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
        marcarModificado();
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}