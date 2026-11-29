package br.unb.estudio.model;

public class Sala {
    private Integer idSala;
    private Integer capacidade;
    private String estudio;

    public Sala() {
    }

    public Sala(Integer idSala, Integer capacidade, String estudio) {
        this.idSala = idSala;
        this.capacidade = capacidade;
        this.estudio = estudio;
    }

    public Integer getIdSala() {
        return idSala;
    }

    public void setIdSala(Integer idSala) {
        this.idSala = idSala;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(Integer capacidade) {
        this.capacidade = capacidade;
    }

    public String getEstudio() {
        return estudio;
    }

    public void setEstudio(String estudio) {
        this.estudio = estudio;
    }
}