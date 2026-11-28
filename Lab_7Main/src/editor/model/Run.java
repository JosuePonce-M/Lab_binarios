package editor.model;

import editor.io.ConstantesEdt;

public class Run {
    private int inicio;
    private int longitud;
    private String fuente;
    private int tamano;
    private int banderas;
    private int rojo, verde, azul;

    public Run(int inicio, int longitud, String fuente, int tamano, int banderas, int rojo, int verde, int azul) {
        this.inicio = inicio;
        this.longitud = longitud;
        this.fuente = fuente;
        this.tamano = tamano;
        this.banderas = banderas;
        this.rojo = rojo;
        this.verde = verde;
        this.azul = azul;
    }

    public int getInicio() {
        return inicio;
    }

    public int getLongitud() {
        return longitud;
    }

    public String getFuente() {
        return fuente;
    }

    public int getTamano() {
        return tamano;
    }

    public int getBanderas() {
        return banderas;
    }

    public int getRojo() {
        return rojo;
    }

    public int getVerde() {
        return verde;
    }

    public int getAzul() {
        return azul;
    }

    public boolean isNegrita() {
        return (banderas & ConstantesEdt.NEGRITA) != 0;
    }

    public boolean isCursiva() {
        return (banderas & ConstantesEdt.CURSIVA) != 0;
    }

    public boolean isSubrayado() {
        return (banderas & ConstantesEdt.SUBRAYADO) != 0;
    }

    public boolean isTachado() {
        return (banderas & ConstantesEdt.TACHADO) != 0;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Run))
            return false;
        Run r = (Run) o;
        return inicio == r.inicio && longitud == r.longitud && fuente.equals(r.fuente) && tamano == r.tamano
                && banderas == r.banderas && rojo == r.rojo && verde == r.verde && azul == r.azul;
    }

}
