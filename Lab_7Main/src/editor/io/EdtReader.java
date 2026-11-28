package editor.io;

import editor.model.DocumentoEdt;
import editor.model.Parrafo;
import editor.model.Run;
import java.io.File;
import java.io.IOException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.zip.CRC32;
public class EdtReader {

    private static final int TAM_CABECERA = 25;
    private static final int TAM_ENTRADA_INDICE = 17;
    private static final int TAM_CRC = 4;
    private static final int MAX_ORIGINAL = 64 * 1024 * 1024;   

 
    public DocumentoEdt leer(File archivo) throws EdtException {
        byte[] todo = leerBytes(archivo);
        try {
            DocumentoEdt doc = new DocumentoEdt();
            long[] offsets = new long[7];   
            int[] largos = new int[7];

            validarCabeceraEIndice(todo, doc, offsets, largos);
            verificarCrc(todo);

            if (offsets[2] == 0) {
                throw new CampoInvalidoException("Falta la sección de texto");
            }
            String texto = leerString(seccion(todo, offsets[2], largos[2]));
            doc.setTexto(texto);

            if (offsets[1] != 0) {
                ByteBuffer meta = seccion(todo, offsets[1], largos[1]);
                doc.setAutor(leerString(meta));
                doc.setTitulo(leerString(meta));
            }
            if (offsets[3] != 0) {
                leerEstilos(seccion(todo, offsets[3], largos[3]), doc, texto.length());
            }
            if (offsets[4] != 0) {
                leerParrafos(seccion(todo, offsets[4], largos[4]), doc, texto.length());
            }
            return doc;
        } catch (BufferUnderflowException e) {
            throw new ArchivoTruncadoException("Archivo incompleto");
        } catch (RuntimeException e) {
            throw new ArchivoCorruptoException("Archivo dañado: " + e.getMessage());
        }
    }
    
    public DocumentoEdt leerTextoParcial(File archivo) throws EdtException {
        byte[] todo = leerBytes(archivo);
        try {
            DocumentoEdt docum = new DocumentoEdt();
            long[] offsets = new long[7];
            int[] largos = new int[7];
            validarCabeceraEIndice(todo, docum, offsets, largos);   
            if (offsets[2] == 0) {
                throw new CampoInvalidoException("Falta la sección de texto");
            }
            docum.setTexto(leerString(seccion(todo, offsets[2], largos[2])));
            return docum;
        } catch (BufferUnderflowException e) {
            throw new ArchivoTruncadoException("Archivo incompleto");
        } catch (RuntimeException e) {
            throw new ArchivoCorruptoException("No se pudo recuperar el texto");
        }
    }
     private static byte[] leerBytes(File archivo) throws EdtException {
        if (archivo == null) {
            throw new ArchivoNoEncontradoException("No se indicó ningún archivo");
        }
        if (archivo.exists() == false) {
            throw new ArchivoNoEncontradoException("No existe el archivo: " + archivo.getName());
        }
        if (archivo.getName().toLowerCase().endsWith(".edt") == false) {
            throw new ExtensionInvalidaException("El archivo debe tener extensión .edt");
        }
        try {
            return Files.readAllBytes(archivo.toPath());
        } catch (IOException e) {
            throw new EdtException("No se pudo leer el archivo: " + e.getMessage());
        }
    }

    private static void validarCabeceraEIndice(byte[] todo, DocumentoEdt doc,
            long[] offsets, int[] largos) throws EdtException {

        // Magic
        if (todo.length < 4) {
            throw new FormatoInvalidoException("No es un archivo EDT");
        }
        if (todo[0] != 0x45 || todo[1] != 0x44 || todo[2] != 0x54 || todo[3] != 0x00) {
            throw new FormatoInvalidoException("No es un archivo EDT");
        }
        if (todo.length < TAM_CABECERA + TAM_CRC) {
            throw new ArchivoTruncadoException("Archivo incompleto");
        }

        ByteBuffer b = ByteBuffer.wrap(todo);   
        b.position(4);

        short version = b.getShort();
        if (version != 1) {
            throw new VersionNoSoportadaException("Versión no soportada: " + version);
        }
        byte banderas = b.get();
        if (banderas != 0) {
            throw new CampoInvalidoException("Banderas no soportadas: " + banderas);
        }
        doc.setFechaCreacion(b.getLong());
        doc.setFechaModificacion(b.getLong());

        short numSecciones = b.getShort();
        if (numSecciones < 1 || numSecciones > 16) {
            throw new CampoInvalidoException("Número de secciones inválido: " + numSecciones);
        }
        int finIndice = TAM_CABECERA + TAM_ENTRADA_INDICE * numSecciones;
        if (finIndice + TAM_CRC > todo.length) {
            throw new ArchivoTruncadoException("Archivo incompleto: el índice excede el tamaño");
        }

        // Índice
        for (int i = 0; i < numSecciones; i++) {
            int tipo = b.get();
            long offset = b.getLong();
            int almacenada = b.getInt();
            int original = b.getInt();

            if (tipo < 1 || tipo > 6) {
                throw new CampoInvalidoException("Tipo de sección inválido: " + tipo);
            }
            if (almacenada < 0 || original < 0 || original > MAX_ORIGINAL) {
                throw new CampoInvalidoException("Longitud de sección inválida");
            }
            if (offset < finIndice || offset + almacenada > todo.length - TAM_CRC) {
                throw new ArchivoTruncadoException("Archivo incompleto: la sección " + tipo + " se sale del archivo");
            }
            offsets[tipo] = offset;
            largos[tipo] = almacenada;
        }
    }

    private static void verificarCrc(byte[] todo) throws EdtException {
        int fin = todo.length - TAM_CRC;
        CRC32 crc = new CRC32();
        crc.update(todo, TAM_CABECERA, fin - TAM_CABECERA);   
        int guardado = ByteBuffer.wrap(todo, fin, TAM_CRC).getInt();
        if ((int) crc.getValue() != guardado) {
            throw new ArchivoCorruptoException("El CRC no coincide: el archivo está dañado");
        }
    }
      private static ByteBuffer seccion(byte[] todo, long offset, int largo) {
        return ByteBuffer.wrap(todo, (int) offset, largo);   
    }

    private static String leerString(ByteBuffer b) throws EdtException {
        int largo = b.getInt();
        if (largo < 0 || largo > b.remaining()) {   
            throw new CampoInvalidoException("Longitud de texto inválida: " + largo);
        }
        byte[] bytes = new byte[largo];
        b.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }
    // secciones
     private static void leerEstilos(ByteBuffer b, DocumentoEdt docum, int largoTexto) throws EdtException {
        int numRuns = b.getInt();
        if (numRuns < 0 || numRuns > b.remaining() / 18) {   
            throw new CampoInvalidoException("Cantidad de runs inválida: " + numRuns);
        }
        for (int i = 0; i < numRuns; i++) {
            int inicio = b.getInt();
            int longitud = b.getInt();
            String fuente = leerString(b);
            short tamano = b.getShort();
            byte banderas = b.get();
            int rojo = b.get() & 0xFF;   
            int verde = b.get() & 0xFF;
            int azul = b.get() & 0xFF;

            if (inicio < 0 || longitud < 0 || (long) inicio + longitud > largoTexto) {
                throw new CampoInvalidoException("Run fuera del texto");
            }
            if (tamano < 6 || tamano > 200) {
                throw new CampoInvalidoException("Tamaño de fuente inválido: " + tamano);
            }
            if ((banderas & 0xF0) != 0) {   
                throw new CampoInvalidoException("Banderas de estilo inválidas: " + banderas);
            }
            docum.agregarRun(new Run(inicio, longitud, fuente, tamano, banderas, rojo, verde, azul));
        }
    }

    private static void leerParrafos(ByteBuffer b, DocumentoEdt docum, int largoTexto) throws EdtException {
        int numParrafos = b.getInt();
        if (numParrafos < 0 || numParrafos > b.remaining() / 10) {   
            throw new CampoInvalidoException("Cantidad de párrafos inválida: " + numParrafos);
        }
        for (int i = 0; i < numParrafos; i++) {
            int inicio = b.getInt();
            byte alineacion = b.get();
            float interlineado = b.getFloat();
            byte tipoLista = b.get();

            if (inicio < 0 || inicio > largoTexto) {
                throw new CampoInvalidoException("Párrafo fuera del texto");
            }
            if (alineacion < 0 || alineacion > 3) {
                throw new CampoInvalidoException("Alineación inválida: " + alineacion);
            }
            if (Float.isNaN(interlineado) || interlineado <= 0 || interlineado > 10) {
                throw new CampoInvalidoException("Interlineado inválido");
            }
            if (tipoLista < 0 || tipoLista > 2) {
                throw new CampoInvalidoException("Tipo de lista inválido: " + tipoLista);
            }
            docum.agregarParrafo(new Parrafo(inicio, alineacion, interlineado, tipoLista));
        }
    }
}

