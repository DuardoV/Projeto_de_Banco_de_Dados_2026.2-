package br.unb.estudio.model;

public class Equipamento {
    private Integer idEquipamento;
    private Integer idEstudio;
    private String nomeEstudio;
    private String nome;
    private String marca;
    private String status;

    public Equipamento() {
    }

    public Equipamento(Integer idEquipamento, Integer idEstudio, String nomeEstudio,
            String nome, String marca, String status) {
        this.idEquipamento = idEquipamento;
        this.idEstudio = idEstudio;
        this.nomeEstudio = nomeEstudio;
        this.nome = nome;
        this.marca = marca;
        this.status = status;
    }

    public Integer getIdEquipamento() {
        return idEquipamento;
    }

    public void setIdEquipamento(Integer idEquipamento) {
        this.idEquipamento = idEquipamento;
    }

    public Integer getIdEstudio() {
        return idEstudio;
    }

    public void setIdEstudio(Integer idEstudio) {
        this.idEstudio = idEstudio;
    }

    public String getNomeEstudio() {
        return nomeEstudio;
    }

    public void setNomeEstudio(String nomeEstudio) {
        this.nomeEstudio = nomeEstudio;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}