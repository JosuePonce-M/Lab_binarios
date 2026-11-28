package editor.ui;

import editor.model.DocumentoEdt;
import editor.model.Parrafo;
import editor.model.Run;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.Element;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyleContext;
import javax.swing.text.StyledDocument;
import java.awt.Color;

public class AdaptadorDocumento {
    public static final String FUENTE_INICIAL = "Arial";
    public static final int TAMANO_INICIAL = 12;

    public static StyledDocument nuevoDocumento() {
        DefaultStyledDocument doc = new DefaultStyledDocument();
        Style base = doc.getStyle(StyleContext.DEFAULT_STYLE);
        StyleConstants.setFontFamily(base, FUENTE_INICIAL);
        StyleConstants.setFontSize(base, TAMANO_INICIAL);
        StyleConstants.setForeground(base, Color.BLACK);
        return doc;
    }

    public static DocumentoEdt aModelo(StyledDocument sd) {
        DocumentoEdt doc = new DocumentoEdt();
        int largo = sd.getLength();
        try {
            doc.setTexto(sd.getText(0, largo));
        } catch (BadLocationException e) {
            doc.setTexto("");
        }

        Run anterior = null;
        int pos = 0;
        while (pos < largo) {
            Element elem = sd.getCharacterElement(pos);
            int fin = Math.min(elem.getEndOffset(), largo);
            Run actual = crearRun(pos, fin - pos, elem.getAttributes());
            if (anterior != null && mismoFormato(anterior, actual)) {
                anterior = crearRun(anterior.getInicio(), anterior.getLongitud() + actual.getLongitud(), elem.getAttributes());
            } else {
                if (anterior != null)
                    doc.agregarRun(anterior);
                anterior = actual;
            }
            pos = fin;
        }
        if (anterior != null)
            doc.agregarRun(anterior);

        Element raiz = sd.getDefaultRootElement();
        for (int i = 0; i < raiz.getElementCount(); i++) {
            Element p = raiz.getElement(i);
            AttributeSet attr = p.getAttributes();
            int alineacion = StyleConstants.getAlignment(attr);
            float interlineado = 1.0f + StyleConstants.getLineSpacing(attr);
            doc.agregarParrafo(new Parrafo(p.getStartOffset(), alineacion, interlineado, 0));
        }
        return doc;
    }

    private static Run crearRun(int inicio, int longitud, AttributeSet attr) {
        int banderas = 0;
        if (StyleConstants.isBold(attr))
            banderas+=1;
        if (StyleConstants.isItalic(attr))
            banderas+=2;
        if (StyleConstants.isUnderline(attr))
            banderas+=4;
        if (StyleConstants.isStrikeThrough(attr))
            banderas+=8;
        Color c = StyleConstants.getForeground(attr);
        return new Run(inicio, longitud, StyleConstants.getFontFamily(attr), StyleConstants.getFontSize(attr),
                banderas, c.getRed(), c.getGreen(), c.getBlue());
    }

    private static boolean mismoFormato(Run a, Run b) {
        return a.getFuente().equals(b.getFuente()) && a.getTamano() == b.getTamano() && a.getBanderas() == b.getBanderas()
                && a.getRojo() == b.getRojo() && a.getVerde() == b.getVerde() && a.getAzul() == b.getAzul();
    }

    public static StyledDocument aStyledDocument(DocumentoEdt doc) {
        StyledDocument sd = nuevoDocumento();
        try {
            sd.insertString(0, doc.getTexto(), null);
        } catch (BadLocationException e) {
            return sd;
        }
        int largo = sd.getLength();

        for (int i = 0; i < doc.getRuns().size(); i++) {
            Run r = doc.getRuns().get(i);
            if (r.getInicio() < 0 || r.getLongitud() <= 0 || r.getInicio() + r.getLongitud() > largo)
                continue;
            SimpleAttributeSet attr = new SimpleAttributeSet();
            StyleConstants.setFontFamily(attr, r.getFuente());
            StyleConstants.setFontSize(attr, r.getTamano());
            StyleConstants.setBold(attr, r.isNegrita());
            StyleConstants.setItalic(attr, r.isCursiva());
            StyleConstants.setUnderline(attr, r.isSubrayado());
            StyleConstants.setStrikeThrough(attr, r.isTachado());
            StyleConstants.setForeground(attr, new Color(r.getRojo(), r.getVerde(), r.getAzul()));
            sd.setCharacterAttributes(r.getInicio(), r.getLongitud(), attr, true);
        }

        for (int i = 0; i < doc.getParrafos().size(); i++) {
            Parrafo p = doc.getParrafos().get(i);
            if (p.getInicio() < 0 || p.getInicio() > largo)
                continue;
            SimpleAttributeSet attr = new SimpleAttributeSet();
            StyleConstants.setAlignment(attr, p.getAlineacion());
            StyleConstants.setLineSpacing(attr, p.getInterlineado() - 1.0f);
            sd.setParagraphAttributes(p.getInicio(), 0, attr, false);
        }
        return sd;
    }
}