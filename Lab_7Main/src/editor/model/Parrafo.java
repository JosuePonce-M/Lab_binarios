package editor.model;

public class Parrafo {
    private int inicio;
    private int alineacion;
    private float interlineado;
    private int tipoLista;

    public Parrafo(int inicio, int alineacion, float interlineado, int tipoLista) {
        this.inicio = inicio;
        this.alineacion = alineacion;
        this.interlineado = interlineado;
        this.tipoLista = tipoLista;
    }

    public int getInicio() {
        return inicio;
    }

    public int getAlineacion() {
        return alineacion;
    }

    public float getInterlineado() {
        return interlineado;
    }

    public int getTipoLista() {
        return tipoLista;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Parrafo))
            return false;
        Parrafo p = (Parrafo) o;
        return inicio == p.inicio && alineacion == p.alineacion && interlineado == p.interlineado && tipoLista == p.tipoLista;
    }
}