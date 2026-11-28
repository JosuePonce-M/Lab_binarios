
package editor.io;

import editor.model.DocumentoEdt;
import editor.model.Parrafo;
import editor.model.Run;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

public class EdtWriter {
 // metodo guardar
    public static void guardar(DocumentoEdt doc, File archivo) throws EdtException {
        try {
           
            byte[][] secciones = new byte[4][];
            secciones[0] = seccionMetadatos(doc);
            secciones[1] = seccionTexto(doc);
            secciones[2] = seccionEstilos(doc);
            secciones[3] = seccionParrafos(doc);
            byte[] tipos = {1, 2, 3, 4};
            int n = secciones.length;

            
            ByteArrayOutputStream cuerpoBytes = new ByteArrayOutputStream();
            DataOutputStream cuerpo = new DataOutputStream(cuerpoBytes);

            long offset = 25 + 17L * n;   
            for (int i = 0; i < n; i++) {
                cuerpo.writeByte(tipos[i]);
                cuerpo.writeLong(offset);
                cuerpo.writeInt(secciones[i].length); 
                cuerpo.writeInt(secciones[i].length);  
                offset = offset + secciones[i].length;
            }
            for (int i = 0; i < n; i++) {
                cuerpo.write(secciones[i]);
            }
            cuerpo.flush();
            byte[] datos = cuerpoBytes.toByteArray();

            CRC32 crc = new CRC32();
            crc.update(datos);

            // 3. Escribir el archivo
            try (DataOutputStream out = new DataOutputStream(
                    new BufferedOutputStream(new FileOutputStream(archivo)))) {
                out.write(new byte[]{0x45, 0x44, 0x54, 0x00}); 
                out.writeShort(1);                              
                out.writeByte(0);                               
                out.writeLong(doc.getFechaCreacion());          
                out.writeLong(System.currentTimeMillis());      
                out.writeShort(n);
                out.write(datos);
                out.writeInt((int) crc.getValue());
            }
        } catch (IOException e) {
            throw new EdtException("No se pudo guardar el archivo: " + e.getMessage());
        }
    }

    // Secciones

    private static byte[] seccionMetadatos(DocumentoEdt doc) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);
        escribirString(out, doc.getAutor());
        escribirString(out, doc.getTitulo());
        out.flush();
        return b.toByteArray();
    }

    private static byte[] seccionTexto(DocumentoEdt doc) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);
        escribirString(out, doc.getTexto());  
        out.flush();
        return b.toByteArray();
    }
   
    private static byte[] seccionEstilos(DocumentoEdt doc) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);
        out.writeInt(doc.getRuns().size());
        for (Run r : doc.getRuns()) {
            out.writeInt(r.getInicio());
            out.writeInt(r.getLongitud());
            escribirString(out, r.getFuente());
            out.writeShort(r.getTamano());
            out.writeByte(r.getBanderas());
            out.writeByte(r.getRojo());
            out.writeByte(r.getVerde());
            out.writeByte(r.getAzul());
        
        }
        out.flush();
        return b.toByteArray();
    }

    private static byte[] seccionParrafos(DocumentoEdt doc) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);
        out.writeInt(doc.getParrafos().size());
        for (Parrafo p : doc.getParrafos()) {
            out.writeInt(p.getInicio());
            out.writeByte(p.getAlineacion());
            out.writeFloat(p.getInterlineado());
            out.writeByte(p.getTipoLista());
        }
        out.flush();
        return b.toByteArray();
    }

  

    private static void escribirString(DataOutputStream out, String s) throws IOException {
        if (s == null) {
            s = "";
        }
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        out.writeInt(bytes.length);  
        out.write(bytes);
    }
}