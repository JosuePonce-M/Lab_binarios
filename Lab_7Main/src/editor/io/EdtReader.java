package editor.io;

import editor.model.DocumentoEdt;

import java.io.File;

public class EdtReader {

    public DocumentoEdt leer(File archivo) throws EdtException {

        throw new EdtException("Abrir aún no implementado");
    }

    //Recuperación parcial cuando el CRC no coincide: devuelve solo el texto si es legible
    public DocumentoEdt leerTextoParcial(File archivo) throws EdtException {

        throw new EdtException("Recuperación parcial aún no implementada");
    }
}