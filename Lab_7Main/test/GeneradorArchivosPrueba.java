import editor.io.*;

import editor.model.DocumentoEdt;
import editor.model.Parrafo;
import editor.model.Run;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;


public class GeneradorArchivosPrueba {

    public static void main(String[] args) throws Exception {
        new File("muestras/dañados").mkdirs();

        //  Muestras buenas 
        File ejemplo1 = new File("muestras/ejemplo1.edt");
        EdtWriter.guardar(crearEjemplo1(), ejemplo1);
        EdtWriter.guardar(crearEjemplo2(), new File("muestras/ejemplo2.edt"));

        byte[] original = Files.readAllBytes(ejemplo1.toPath());

        // - Muestras dañadas 
        // 1. Truncado a la mitad
        guardarBytes("muestras/dañados/truncado.edt", Arrays.copyOf(original, original.length / 2));

        // 2. Un byte alterado 
        byte[] alterado = original.clone();
        alterado[alterado.length - 5] = (byte) (alterado[alterado.length - 5] ^ 1);
        guardarBytes("muestras/dañados/byte_alterado.edt", alterado);

        // 3. Extensión cambiada 
        guardarBytes("muestras/dañados/extension_cambiada.txt", original);

        // 4. Magic falso 
        byte[] magicFalso = original.clone();
        magicFalso[0] = 'X';
        guardarBytes("muestras/dañados/magic_falso.edt", magicFalso);

        // 5. Versión no soportada 
        byte[] version2 = original.clone();
        version2[4] = 0;
        version2[5] = 2;
        guardarBytes("muestras/dañados/version_2.edt", version2);

        // 6. Número de secciones absurdo 
        byte[] secciones = original.clone();
        secciones[23] = (byte) (500 >> 8);
        secciones[24] = (byte) 500;
        guardarBytes("muestras/dañados/secciones_absurdas.edt", secciones);

        System.out.println("Muestras creadas en la carpeta muestras/");
    }

    // 
    public static DocumentoEdt crearEjemplo1() {
        DocumentoEdt doc = new DocumentoEdt();
        doc.setAutor("Equipo 4");
        doc.setTitulo("Ejemplo 1");
        doc.setFechaCreacion(1795870000000L);
        doc.setTexto("Hola mundo");
        doc.agregarRun(new Run(0, 4, "Arial", 16, ConstantesEdt.NEGRITA, 255, 0, 0));
        doc.agregarRun(new Run(4, 6, "Arial", 12, 0, 0, 0, 0));
        doc.agregarParrafo(new Parrafo(0, ConstantesEdt.IZQUIERDA, 1.0f, ConstantesEdt.SIN_LISTA));
        return doc;
    }

    // Dos párrafos con tildes
    public static DocumentoEdt crearEjemplo2() {
        DocumentoEdt doc = new DocumentoEdt();
        doc.setAutor("Josué David Ponce");
        doc.setTitulo("Ejemplo 2: año y acentos");
        doc.setFechaCreacion(1795870000000L);
        String linea1 = "Título centrado\n";
        String linea2 = "Cursiva, subrayado y tachado en el año 2026.";
        doc.setTexto(linea1 + linea2);

        int todos = ConstantesEdt.NEGRITA + ConstantesEdt.CURSIVA + ConstantesEdt.SUBRAYADO + ConstantesEdt.TACHADO;
        doc.agregarRun(new Run(0, linea1.length(), "Times New Roman", 20, todos, 0, 0, 200));
        doc.agregarRun(new Run(linea1.length(), linea2.length(), "Arial", 12, ConstantesEdt.CURSIVA, 30, 120, 30));
        doc.agregarParrafo(new Parrafo(0, ConstantesEdt.CENTRO, 1.0f, ConstantesEdt.SIN_LISTA));
        doc.agregarParrafo(new Parrafo(linea1.length(), ConstantesEdt.JUSTIFICADO, 1.5f, ConstantesEdt.SIN_LISTA));
        return doc;
    }

    private static void guardarBytes(String ruta, byte[] bytes) throws Exception {
        Files.write(new File(ruta).toPath(), bytes);
    }
}
