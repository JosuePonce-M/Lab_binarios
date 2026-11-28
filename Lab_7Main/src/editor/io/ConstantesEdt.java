package editor.io;

public class ConstantesEdt {
    //Cabecera
    public static final byte[] MAGIC = {0x45, 0x44, 0x54, 0x00};
    public static final short VERSION = 1;
    public static final int TAM_CABECERA = 25;
    public static final int TAM_ENTRADA_INDICE = 17;
    public static final int TAM_CRC = 4;
    public static final String EXTENSION = ".edt";

    //Banderas de cabecera
    public static final int COMPRIMIDO = 1;
    public static final int CIFRADO = 2;

    //Tipos de sección
    public static final byte SEC_METADATOS = 1;
    public static final byte SEC_TEXTO = 2;
    public static final byte SEC_ESTILOS = 3;
    public static final byte SEC_PARRAFOS = 4;
    public static final byte SEC_TABLAS = 5;
    public static final byte SEC_IMAGENES = 6;

    //Banderas de estilo (bit 0 a bit 3)
    public static final int NEGRITA = 1;
    public static final int CURSIVA = 2;
    public static final int SUBRAYADO = 4;
    public static final int TACHADO = 8;
    public static final int ESTILOS_VALIDOS = 15;

    //Alineación
    public static final int IZQUIERDA = 0;
    public static final int CENTRO = 1;
    public static final int DERECHA = 2;
    public static final int JUSTIFICADO = 3;

    //Tipo de lista
    public static final int SIN_LISTA = 0;
    public static final int VINETA = 1;
    public static final int NUMERADA = 2;

    //Rangos válidos (sección 4.6)
    public static final int MIN_SECCIONES = 1;
    public static final int MAX_SECCIONES = 16;
    public static final int MAX_LONGITUD_ORIGINAL = 64 * 1024 * 1024;
    public static final int MIN_TAM_FUENTE = 6;
    public static final int MAX_TAM_FUENTE = 200;
}