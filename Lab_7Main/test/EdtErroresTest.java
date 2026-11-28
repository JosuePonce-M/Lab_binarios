import editor.io.*;

import editor.model.DocumentoEdt;
import java.io.File;
import static org.junit.Assert.*;
import org.junit.Test;

// Usa los archivos de muestras/dañados/ (crearlos antes con GeneradorArchivosPrueba)
public class EdtErroresTest {

    private static final String DANADOS = "muestras/dañados/";

    @Test
    public void archivoNoEncontrado() {
        assertThrows(ArchivoNoEncontradoException.class,
                () -> new EdtReader().leer(new File("muestras/no_existe.edt")));
    }

    @Test
    public void extensionInvalida() {
        assertThrows(ExtensionInvalidaException.class,
                () -> new EdtReader().leer(new File(DANADOS + "extension_cambiada.txt")));
    }

    @Test
    public void magicFalso() {
        assertThrows(FormatoInvalidoException.class,
                () -> new EdtReader().leer(new File(DANADOS + "magic_falso.edt")));
    }

    @Test
    public void versionNoSoportada() {
        assertThrows(VersionNoSoportadaException.class,
                () -> new EdtReader().leer(new File(DANADOS + "version_2.edt")));
    }

    @Test
    public void archivoTruncado() {
        assertThrows(ArchivoTruncadoException.class,
                () -> new EdtReader().leer(new File(DANADOS + "truncado.edt")));
    }

    @Test
    public void byteAlteradoFallaElCrc() {
        assertThrows(ArchivoCorruptoException.class,
                () -> new EdtReader().leer(new File(DANADOS + "byte_alterado.edt")));
    }

    @Test
    public void numeroDeSeccionesAbsurdo() {
        assertThrows(CampoInvalidoException.class,
                () -> new EdtReader().leer(new File(DANADOS + "secciones_absurdas.edt")));
    }

    @Test
    public void recuperacionParcialDelTexto() throws Exception {
        DocumentoEdt parcial = new EdtReader().leerTextoParcial(new File(DANADOS + "byte_alterado.edt"));
        assertEquals("Hola mundo", parcial.getTexto());
    }

    @Test
    public void lectorMetadatosTambienValida() {
        assertThrows(FormatoInvalidoException.class,
                () -> new LectorMetadatos().leer(new File(DANADOS + "magic_falso.edt")));
    }
}
