package editor.io;

import editor.model.DocumentoEdt;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

public class LectorMetadatos {
    private static final int TAM_CABECERA = 25;
    private static final int TAM_ENTRADA_INDICE = 17;
    private static final int TAM_CRC = 4;
    
    public DocumentoEdt leer(File archivo) throws EdtException {
       if (archivo == null) {
            throw new ArchivoNoEncontradoException("No se indicó ningún archivo");
        }
        if (archivo.exists() == false) {
            throw new ArchivoNoEncontradoException("No existe el archivo: " + archivo.getName());
        }
        if (archivo.getName().toLowerCase().endsWith(".edt") == false) {
            throw new ExtensionInvalidaException("El archivo debe tener extensión .edt");
        }

        try (RandomAccessFile raf = new RandomAccessFile(archivo, "r")) {
            long tamArchivo = raf.length();

         
            if (tamArchivo < 4) {
                throw new FormatoInvalidoException("No es un archivo EDT");
            }
            byte[] magic = new byte[4];
            raf.readFully(magic);
            if (magic[0] != 0x45 || magic[1] != 0x44 || magic[2] != 0x54 || magic[3] != 0x00) {
                throw new FormatoInvalidoException("No es un archivo EDT");
            }
            if (tamArchivo < TAM_CABECERA + TAM_CRC) {
                throw new ArchivoTruncadoException("Archivo incompleto");
            }

         
            short version = raf.readShort();
            if (version != 1) {
                throw new VersionNoSoportadaException("Versión no soportada: " + version);
            }
            byte banderas = raf.readByte();
            if (banderas != 0) {
                throw new CampoInvalidoException("Banderas no soportadas: " + banderas);
            }

            DocumentoEdt doc = new DocumentoEdt();
            doc.setFechaCreacion(raf.readLong());
            doc.setFechaModificacion(raf.readLong());

            short numSecciones = raf.readShort();
            if (numSecciones < 1 || numSecciones > 16) {
                throw new CampoInvalidoException("Número de secciones inválido: " + numSecciones);
            }
            long finIndice = TAM_CABECERA + (long) TAM_ENTRADA_INDICE * numSecciones;
            if (finIndice + TAM_CRC > tamArchivo) {
                throw new ArchivoTruncadoException("Archivo incompleto: el índice excede el tamaño");
            }

            // Buscar en el índice la sección de metadatos 
            for (int i = 0; i < numSecciones; i++) {
                raf.seek(TAM_CABECERA + (long) TAM_ENTRADA_INDICE * i); 
                int tipo = raf.readByte();
                long offset = raf.readLong();
                int almacenada = raf.readInt();

                if (tipo == 1) {
                    if (offset < finIndice || almacenada < 0 || offset + almacenada > tamArchivo - TAM_CRC) {
                        throw new ArchivoTruncadoException("Archivo incompleto: los metadatos se salen del archivo");
                    }
                    raf.seek(offset);  
                    long finSeccion = offset + almacenada;
                    doc.setAutor(leerString(raf, finSeccion));
                    doc.setTitulo(leerString(raf, finSeccion));
                    return doc;
                }
            }
            return doc;  

        } catch (EOFException e) {
            throw new ArchivoTruncadoException("Archivo incompleto");
        } catch (IOException e) {
            throw new EdtException("No se pudo leer el archivo: " + e.getMessage());
        }
    }

    private static String leerString(RandomAccessFile raf, long finSeccion) throws IOException, EdtException {
        int largo = raf.readInt();
        if (largo < 0 || raf.getFilePointer() + largo > finSeccion) {   
            throw new CampoInvalidoException("Longitud de texto inválida: " + largo);
        }
        byte[] bytes = new byte[largo];
        raf.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}