package br.unb.estudio.dto;

import java.math.BigDecimal;
import java.util.List;

public class AgendamentoCompletoDTO {
    // Dados do Agendamento
    private Integer idArtista;
    private Integer idSecretario;
    private String dataReserva;
    private BigDecimal valorTotal;

    // Dados da Sessão vinculada
    private Integer idSala;
    private Integer idSlot;
    private String dataHoraSessao;
    private String tipoSessao;
    private String statusSessao;
    private List<Integer> engenheirosIds;

    // Pagamento inicial (opcional)
    private BigDecimal valorPagamentoInicial;
    private String metodoPagamento;

    public AgendamentoCompletoDTO() {
    }

    public Integer getIdArtista() {
        return idArtista;
    }

    public void setIdArtista(Integer idArtista) {
        this.idArtista = idArtista;
    }

    public Integer getIdSecretario() {
        return idSecretario;
    }

    public void setIdSecretario(Integer idSecretario) {
        this.idSecretario = idSecretario;
    }

    public String getDataReserva() {
        return dataReserva;
    }

    public void setDataReserva(String dataReserva) {
        this.dataReserva = dataReserva;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public Integer getIdSala() {
        return idSala;
    }

    public void setIdSala(Integer idSala) {
        this.idSala = idSala;
    }

    public Integer getIdSlot() {
        return idSlot;
    }

    public void setIdSlot(Integer idSlot) {
        this.idSlot = idSlot;
    }

    public String getDataHoraSessao() {
        return dataHoraSessao;
    }

    public void setDataHoraSessao(String dataHoraSessao) {
        this.dataHoraSessao = dataHoraSessao;
    }

    public String getTipoSessao() {
        return tipoSessao;
    }

    public void setTipoSessao(String tipoSessao) {
        this.tipoSessao = tipoSessao;
    }

    public String getStatusSessao() {
        return statusSessao;
    }

    public void setStatusSessao(String statusSessao) {
        this.statusSessao = statusSessao;
    }

    public List<Integer> getEngenheirosIds() {
        return engenheirosIds;
    }

    public void setEngenheirosIds(List<Integer> engenheirosIds) {
        this.engenheirosIds = engenheirosIds;
    }

    public BigDecimal getValorPagamentoInicial() {
        return valorPagamentoInicial;
    }

    public void setValorPagamentoInicial(BigDecimal valorPagamentoInicial) {
        this.valorPagamentoInicial = valorPagamentoInicial;
    }

    public String getMetodoPagamento() {
        return metodoPagamento;
    }

    public void setMetodoPagamento(String metodoPagamento) {
        this.metodoPagamento = metodoPagamento;
    }
}