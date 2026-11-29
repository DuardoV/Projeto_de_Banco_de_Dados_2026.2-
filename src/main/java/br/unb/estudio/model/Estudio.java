package br.unb.estudio.model;

public class Estudio {
    private Integer idEstudio;
    private String nome;

    public Estudio() {
    }

    public Estudio(Integer idEstudio, String nome) {
        this.idEstudio = idEstudio;
        this.nome = nome;
    }

    public Integer getIdEstudio() {
        return idEstudio;
    }

    public void setIdEstudio(Integer idEstudio) {
        this.idEstudio = idEstudio;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}