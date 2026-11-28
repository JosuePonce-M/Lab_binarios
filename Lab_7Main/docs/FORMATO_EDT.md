# Formato EDT — versión 1



## 1. Reglas generales

| Regla | Valor |
|---|---|
| Orden de bytes | Big-endian (el predeterminado de `DataOutputStream` y `ByteBuffer`) |
| Strings | `int` con la longitud **en bytes** + bytes UTF-8 estándar (nunca `writeUTF`) |
| Posiciones y longitudes de texto (runs y párrafos) | Caracteres Java (UTF-16), igual que `JTextPane` |
| Colores | 3 bytes: R, G, B (0 a 255, se leen sin signo con `& 0xFF`) |
| Fechas | `long` con milisegundos desde 1970 |

## 2. Estructura del archivo

```
[ Cabecera 25 B ][ Índice 17 B × N ][ Secciones ... ][ CRC32 4 B ]
```

### 2.1 Cabecera (25 bytes)

| Offset | Tamaño | Campo | Valor |
|---|---|---|---|
| 0 – 3 | 4 B | Magic | `45 44 54 00` («EDT» + byte nulo) |
| 4 – 5 | 2 B (short) | Versión | `1` |
| 6 | 1 B | Banderas | Siempre `0`: sin compresión ni cifrado |
| 7 – 14 | 8 B (long) | Fecha de creación | Se conserva al volver a guardar |
| 15 – 22 | 8 B (long) | Fecha de modificación | Hora actual en cada guardado |
| 23 – 24 | 2 B (short) | N.º de secciones | `4` en los archivos que genera el editor |

### 2.2 Índice (17 bytes por sección)

| Tamaño | Campo | Descripción |
|---|---|---|
| 1 B | Tipo | 1 Metadatos, 2 Texto, 3 Estilos, 4 Párrafos (5 Tablas y 6 Imágenes no se usan) |
| 8 B (long) | Offset | Posición de la sección medida desde el inicio del archivo |
| 4 B (int) | Longitud almacenada | Bytes que ocupa la sección en disco |
| 4 B (int) | Longitud original | Igual a la almacenada, porque no hay compresión |

La primera sección empieza en `25 + 17 × N`. Cada sección siguiente empieza donde termina la anterior.
El writer las escribe siempre en el orden 1, 2, 3, 4.

### 2.3 Contenido de cada sección

**Metadatos (tipo 1)**

| Campo | Tipo |
|---|---|
| Autor | string |
| Título | string |

**Texto (tipo 2)**

| Campo | Tipo |
|---|---|
| Texto completo | string (`int` longitud en bytes + bytes UTF-8) |

**Estilos (tipo 3)**

| Campo | Tipo |
|---|---|
| N.º de runs | int |
| Por cada run: inicio | int (caracteres) |
| longitud | int (caracteres) |
| fuente | string |
| tamaño | short |
| banderas | byte (bit 0 negrita, bit 1 cursiva, bit 2 subrayado, bit 3 tachado) |
| color | 3 B (R, G, B) |

Un run ocupa como mínimo 18 bytes (con nombre de fuente vacío).

**Párrafos (tipo 4)**

| Campo | Tipo |
|---|---|
| N.º de párrafos | int |
| Por cada párrafo: inicio | int (caracteres) |
| alineación | byte (0 izquierda, 1 centro, 2 derecha, 3 justificado) |
| interlineado | float |
| tipo de lista | byte (0 ninguna, 1 viñeta, 2 numerada) |

Cada párrafo ocupa 10 bytes. Valores por defecto: alineación 0, interlineado 1.0, tipo de lista 0.

### 2.4 Pie: CRC32 (4 bytes)

El CRC32 cubre exactamente desde el byte 25 hasta el byte anterior al pie: el índice y todas las secciones, tal como están en disco.
No cubre la cabecera. Por eso, al volver a guardar un archivo solo cambian los 8 bytes de la fecha de modificación (15 – 22) y el CRC sigue igual.

## 3. Orden de procesamiento

**Al escribir (`EdtWriter.guardar`):**
1. Cada sección se serializa a su propio `byte[]`.
2. Se arma en memoria el cuerpo: índice + secciones, calculando los offsets con las longitudes.
3. Se calcula el CRC32 del cuerpo.
4. Se escribe cabecera → cuerpo → CRC.

**Al leer (`EdtReader.leer`):**
1. El archivo existe y termina en `.edt`.
2. Magic → versión → banderas.
3. N.º de secciones y rangos del índice contra el tamaño real del archivo.
4. CRC32.
5. Deserialización de cada sección, validando cada valor antes de reservar memoria.

## 4. Campos omitidos y decisiones del equipo

| Elemento | Decisión |
|---|---|
| Color de resaltado en los runs | **No se guarda.** El run termina después del color de fuente (3 B). |
| Compresión (bandera bit 0) | No implementada. La bandera se escribe en 0. |
| Cifrado (bandera bit 1) | No implementado. La bandera se escribe en 0. |
| Banderas de cabecera distintas de 0 | El lector las rechaza con `CampoInvalidoException`. |
| Tablas (tipo 5) e imágenes (tipo 6) | No se usan. El lector acepta los tipos 1 a 6 en el índice, pero solo interpreta 1 a 4. |
| Nivel B elegido | Importar/exportar TXT y lectura de metadatos por acceso aleatorio. |

## 5. Validación de rangos

| Campo | Rango válido | Si no se cumple |
|---|---|---|
| N.º de secciones | 1 a 16 | `CampoInvalidoException` |
| Tipo de sección | 1 a 6 | `CampoInvalidoException` |
| Offset + longitud almacenada | Desde el fin del índice hasta antes del CRC | `ArchivoTruncadoException` |
| Longitud original | 0 a 64 MB | `CampoInvalidoException` |
| Longitud de un string | 0 a lo que queda de la sección | `CampoInvalidoException` |
| N.º de runs | ≥ 0 y ≤ bytes restantes / 18 | `CampoInvalidoException` |
| N.º de párrafos | ≥ 0 y ≤ bytes restantes / 10 | `CampoInvalidoException` |
| Inicio + longitud de un run | Dentro de la longitud del texto | `CampoInvalidoException` |
| Tamaño de fuente | 6 a 200 | `CampoInvalidoException` |
| Banderas de estilo | Solo bits 0 a 3 | `CampoInvalidoException` |
| Alineación / tipo de lista | 0 a 3 / 0 a 2 | `CampoInvalidoException` |
| Interlineado | Mayor que 0 y hasta 10 | `CampoInvalidoException` |

Cualquier error inesperado durante la lectura se traduce a una `EdtException`. El lector nunca lanza `NullPointerException`, `NegativeArraySizeException` ni `OutOfMemoryError` ante un archivo .

## 6. Manejo de errores

| Caso | Excepción |
|---|---|
| El archivo no existe | `ArchivoNoEncontradoException` |
| Extensión distinta de `.edt` | `ExtensionInvalidaException` |
| Magic incorrecto | `FormatoInvalidoException` («No es un archivo EDT») |
| Versión distinta de 1 | `VersionNoSoportadaException` (incluye la versión encontrada) |
| Archivo cortado o índice que excede el tamaño | `ArchivoTruncadoException` («Archivo incompleto») |
| CRC no coincide | `ArchivoCorruptoException` |
| Campos absurdos | `CampoInvalidoException` |

**Recuperación parcial:** si el CRC falla, `EdtReader.leerTextoParcial(File)` valida la cabecera y el índice, salta la verificación del CRC y devuelve un `DocumentoEdt` con solo el texto.

## 7. Lectura por acceso aleatorio

`LectorMetadatos.leer(File)` usa `RandomAccessFile` y `seek()` para leer solo la cabecera, recorrer el índice y saltar directo a la sección de metadatos. El texto, los estilos y los párrafos nunca se leen.
Devuelve un `DocumentoEdt` con autor, título y fechas, y el texto vacío. No verifica el CRC, porque eso obligaría a leer el archivo completo.

## 8. Offsets reales de `muestras/ejemplo1.edt`

Documento: texto «Hola mundo», con «Hola» en Arial 16, negrita, rojo (255, 0, 0) y « mundo» en Arial 12, normal, negro. Un párrafo alineado a la izquierda.
Tamaño total: **200 bytes**, con 4 secciones y sin compresión.

| Offset | Bytes | Contenido | Valor |
|---|---|---|---|
| 0 – 3 | 4 | Magic | `45 44 54 00` |
| 4 – 5 | 2 | Versión | 1 |
| 6 | 1 | Banderas | 0 |
| 7 – 14 | 8 | Fecha de creación | 1795870000000 |
| 15 – 22 | 8 | Fecha de modificación | 1795878242112 (cambia en cada guardado) |
| 23 – 24 | 2 | N.º de secciones | 4 |
| 25 – 92 | 68 (4 × 17) | Índice | ver tabla siguiente |
| 93 – 117 | 25 | Metadatos (tipo 1) | autor «Equipo 4», título «Ejemplo 1» |
| 118 – 131 | 14 | Texto (tipo 2) | «Hola mundo» |
| 132 – 181 | 50 | Estilos (tipo 3) | 2 runs |
| 182 – 195 | 14 | Párrafos (tipo 4) | 1 párrafo |
| 196 – 199 | 4 | CRC32 | `35 7D 34 5A` |

**Entradas del índice:**

| Offset de la entrada | Tipo | Offset de la sección | Long. almacenada | Long. original |
|---|---|---|---|---|
| 25 – 41 | 1 Metadatos | 93 | 25 | 25 |
| 42 – 58 | 2 Texto | 118 | 14 | 14 |
| 59 – 75 | 3 Estilos | 132 | 50 | 50 |
| 76 – 92 | 4 Párrafos | 182 | 14 | 14 |

**Detalle de las secciones:**

| Offset | Bytes | Campo | Valor |
|---|---|---|---|
| 93 – 96 | 4 | Longitud del autor | 8 |
| 97 – 104 | 8 | Autor | «Equipo 4» |
| 105 – 108 | 4 | Longitud del título | 9 |
| 109 – 117 | 9 | Título | «Ejemplo 1» |
| 118 – 121 | 4 | Longitud del texto en bytes | 10 |
| 122 – 131 | 10 | Texto | «Hola mundo» |
| 132 – 135 | 4 | N.º de runs | 2 |
| 136 – 158 | 23 | Run 1 | inicio 0, longitud 4, «Arial», 16, banderas `01`, color `FF 00 00` |
| 159 – 181 | 23 | Run 2 | inicio 4, longitud 6, «Arial», 12, banderas `00`, color `00 00 00` |
| 182 – 185 | 4 | N.º de párrafos | 1 |
| 186 – 195 | 10 | Párrafo 1 | inicio 0, alineación 0, interlineado 1.0 (`3F 80 00 00`), lista 0 |

** comvertido a  hexadecimal completo:**

```
0000  45 44 54 00 00 01 00 00 00 01 a2 22 31 83 80 00
0016  00 01 a2 22 af 47 40 00 04 01 00 00 00 00 00 00
0032  00 5d 00 00 00 19 00 00 00 19 02 00 00 00 00 00
0048  00 00 76 00 00 00 0e 00 00 00 0e 03 00 00 00 00
0064  00 00 00 84 00 00 00 32 00 00 00 32 04 00 00 00
0080  00 00 00 00 b6 00 00 00 0e 00 00 00 0e 00 00 00
0096  08 45 71 75 69 70 6f 20 34 00 00 00 09 45 6a 65
0112  6d 70 6c 6f 20 31 00 00 00 0a 48 6f 6c 61 20 6d
0128  75 6e 64 6f 00 00 00 02 00 00 00 00 00 00 00 04
0144  00 00 00 05 41 72 69 61 6c 00 10 01 ff 00 00 00
0160  00 00 04 00 00 00 06 00 00 00 05 41 72 69 61 6c
0176  00 0c 00 00 00 00 00 00 00 01 00 00 00 00 00 3f
0192  80 00 00 00 35 7d 34 5a
```

(Offsets del volcado en decimal.)

## 9. Archivos de muestra

Todos los archivos de `muestras/` se generan con la clase `GeneradorArchivosPrueba` (carpeta `test/`, se ejecuta con *Run File*).

| Archivo | Qué se le hizo | Excepción esperada |
|---|---|---|
| `ejemplo1.edt` | Documento válido («Hola mundo») | ninguna |
| `ejemplo2.edt` | Documento válido con tildes, ñ, dos párrafos y los 4 estilos | ninguna |
| `dañados/truncado.edt` | `ejemplo1.edt` cortado a la mitad (100 bytes) | `ArchivoTruncadoException` |
| `dañados/byte_alterado.edt` | Se cambió un bit del último byte de la sección de párrafos | `ArchivoCorruptoException` |
| `dañados/extension_cambiada.txt` | Contenido válido con extensión `.txt` | `ExtensionInvalidaException` |
| `dañados/magic_falso.edt` | Primer byte cambiado a `X` | `FormatoInvalidoException` |
| `dañados/version_2.edt` | Versión cambiada a 2 | `VersionNoSoportadaException` |
| `dañados/secciones_absurdas.edt` | N.º de secciones cambiado a 500 | `CampoInvalidoException` |

Las pruebas `EdtRoundTripTest` y `EdtErroresTest` (JUnit 4) usan estos archivos.
