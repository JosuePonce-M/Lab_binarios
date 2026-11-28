package editor.model;

import java.util.ArrayList;

public class DocumentoEdt {
    private String autor;
    private String titulo;
    private String texto;
    private long fechaCreacion;
    private long fechaModificacion;
    private ArrayList<Run> runs;
    private ArrayList<Parrafo> parrafos;

    public DocumentoEdt() {
        autor = "";
        titulo = "";
        texto = "";
        fechaCreacion = 0;
        fechaModificacion = 0;
        runs = new ArrayList<Run>();
        parrafos = new ArrayList<Parrafo>();
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public long getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(long fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public long getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(long fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public ArrayList<Run> getRuns() {
        return runs;
    }

    public void agregarRun(Run run) {
        runs.add(run);
    }

    public ArrayList<Parrafo> getParrafos() {
        return parrafos;
    }

    public void agregarParrafo(Parrafo parrafo) {
        parrafos.add(parrafo);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof DocumentoEdt))
            return false;
        DocumentoEdt d = (DocumentoEdt) o;
        return autor.equals(d.autor) && titulo.equals(d.titulo) && texto.equals(d.texto)
                && runs.equals(d.runs) && parrafos.equals(d.parrafos);
    }
}