package br.unb.estudio.dto;

public class SlotDTO {
    private Integer idSlot;
    private Integer idSala;
    private String horaInicio;
    private String horaFim;

    public SlotDTO() {
    }

    public SlotDTO(Integer idSlot, Integer idSala, String horaInicio, String horaFim) {
        this.idSlot = idSlot;
        this.idSala = idSala;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }

    public Integer getIdSlot() {
        return idSlot;
    }

    public void setIdSlot(Integer idSlot) {
        this.idSlot = idSlot;
    }

    public Integer getIdSala() {
        return idSala;
    }

    public void setIdSala(Integer idSala) {
        this.idSala = idSala;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(String horaFim) {
        this.horaFim = horaFim;
    }
}