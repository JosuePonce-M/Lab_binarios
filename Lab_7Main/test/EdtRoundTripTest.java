import editor.io.*;

import editor.model.DocumentoEdt;
import editor.model.Parrafo;
import editor.model.Run;
import java.io.File;
import java.nio.file.Files;
import static org.junit.Assert.*;
import org.junit.Test;

public class EdtRoundTripTest {

    // Guarda en un archivo temporal 
    private DocumentoEdt idaYVuelta(DocumentoEdt doc) throws Exception {
        File archivo = File.createTempFile("prueba", ".edt");
        archivo.deleteOnExit();
        EdtWriter.guardar(doc, archivo);
        return new EdtReader().leer(archivo);
    }

    @Test
    public void idaYVueltaModelo() throws Exception {
        DocumentoEdt original = GeneradorArchivosPrueba.crearEjemplo1();
        DocumentoEdt leido = idaYVuelta(original);
        assertEquals(original, leido);
        assertEquals(original.getFechaCreacion(), leido.getFechaCreacion());
    }

    @Test
    public void idaYVueltaBytes() throws Exception {
        File primero = File.createTempFile("primero", ".edt");
        File segundo = File.createTempFile("segundo", ".edt");
        primero.deleteOnExit();
        segundo.deleteOnExit();

        EdtWriter.guardar(GeneradorArchivosPrueba.crearEjemplo2(), primero);   
        DocumentoEdt leido = new EdtReader().leer(primero);             
        Thread.sleep(5);                                                  
        EdtWriter.guardar(leido, segundo);                               

        byte[] a = Files.readAllBytes(primero.toPath());
        byte[] b = Files.readAllBytes(segundo.toPath());
        assertEquals(a.length, b.length);
        for (int i = 0; i < a.length; i++) {
            boolean esFechaModificacion = i >= 15 && i <= 22;
            if (esFechaModificacion == false) {
                assertEquals("Byte distinto en la posición " + i, a[i], b[i]);
            }
        }
    }

    @Test
    public void documentoVacio() throws Exception {
        DocumentoEdt vacio = new DocumentoEdt();
        DocumentoEdt leido = idaYVuelta(vacio);
        assertEquals("", leido.getTexto());
        assertEquals(0, leido.getRuns().size());
        assertEquals(0, leido.getParrafos().size());
    }

    @Test
    public void caracteresEspeciales() throws Exception {
        DocumentoEdt doc = new DocumentoEdt();
        String texto = "áéíóú ÁÉÍÓÚ ñÑ ¿¡ ü 😀🎉";
        doc.setTexto(texto);
        doc.agregarRun(new Run(0, texto.length(), "Arial", 12, 0, 0, 0, 0));   
        DocumentoEdt leido = idaYVuelta(doc);
        assertEquals(texto, leido.getTexto());
        assertEquals(doc, leido);
    }

    @Test
    public void dieciseisCombinacionesDeBanderas() throws Exception {
        DocumentoEdt doc = new DocumentoEdt();
        doc.setTexto("ABCDEFGHIJKLMNOP");   // 16 letras
        for (int banderas = 0; banderas < 16; banderas++) {
            doc.agregarRun(new Run(banderas, 1, "Arial", 12, banderas, 0, 0, 0));
        }
        DocumentoEdt leido = idaYVuelta(doc);
        for (int banderas = 0; banderas < 16; banderas++) {
            assertEquals(banderas, leido.getRuns().get(banderas).getBanderas());
        }
    }

    @Test
    public void colorAltoNoSeVuelveNegativo() throws Exception {
        DocumentoEdt doc = new DocumentoEdt();
        doc.setTexto("Color");
        doc.agregarRun(new Run(0, 5, "Arial", 12, 0, 255, 200, 128));
        Run leido = idaYVuelta(doc).getRuns().get(0);
        assertEquals(255, leido.getRojo());
        assertEquals(200, leido.getVerde());
        assertEquals(128, leido.getAzul());
    }

    @Test
    public void lectorMetadatosSinCargarDocumento() throws Exception {
        File archivo = File.createTempFile("meta", ".edt");
        archivo.deleteOnExit();
        DocumentoEdt original = GeneradorArchivosPrueba.crearEjemplo2();
        EdtWriter.guardar(original, archivo);

        DocumentoEdt meta = new LectorMetadatos().leer(archivo);
        assertEquals(original.getAutor(), meta.getAutor());
        assertEquals(original.getTitulo(), meta.getTitulo());
        assertEquals(original.getFechaCreacion(), meta.getFechaCreacion());
        assertEquals("", meta.getTexto());   
    }
}
