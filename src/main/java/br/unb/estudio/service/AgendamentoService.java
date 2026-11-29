package br.unb.estudio.service;

import br.unb.estudio.config.ConnectionFactory;
import br.unb.estudio.dao.AgendamentoDAO;
import br.unb.estudio.dao.PagamentoDAO;
import br.unb.estudio.dao.SessaoDAO;
import br.unb.estudio.dto.AgendamentoCompletoDTO;
import br.unb.estudio.model.Agendamento;
import br.unb.estudio.model.Pagamento;
import br.unb.estudio.model.Sessao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

public class AgendamentoService {
    private final AgendamentoDAO agendamentoDAO = new AgendamentoDAO();
    private final SessaoDAO sessaoDAO = new SessaoDAO();
    private final PagamentoDAO pagamentoDAO = new PagamentoDAO();

    public Map<String, Object> criarAgendamentoCompleto(AgendamentoCompletoDTO dto) throws SQLException {
        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Cria o Agendamento
                Agendamento ag = new Agendamento();
                ag.setIdArtista(dto.getIdArtista());
                ag.setIdSecretario(dto.getIdSecretario());
                ag.setDataReserva(dto.getDataReserva());
                ag.setValorTotal(dto.getValorTotal());
                int idAgendamento = agendamentoDAO.inserir(conn, ag);

                // 2. Cria a Sessão (dispara o TRIGGER trg_validar_conflito_sessao no
                // PostgreSQL)
                Sessao sessao = new Sessao();
                sessao.setIdAgendamento(idAgendamento);
                sessao.setIdSala(dto.getIdSala());
                sessao.setIdSlot(dto.getIdSlot());
                sessao.setDataHora(dto.getDataHoraSessao());
                sessao.setTipo(dto.getTipoSessao());
                sessao.setStatus(dto.getStatusSessao() != null ? dto.getStatusSessao() : "Agendada");
                int idSessao = sessaoDAO.inserir(conn, sessao);

                // 3. Vincula Engenheiros de Som (tabela associativa N:N)
                if (dto.getEngenheirosIds() != null) {
                    for (Integer idEng : dto.getEngenheirosIds()) {
                        sessaoDAO.vincularEngenheiro(conn, idSessao, idEng);
                    }
                }

                // 4. Registra Pagamento inicial, se informado
                if (dto.getValorPagamentoInicial() != null
                        && dto.getValorPagamentoInicial().compareTo(BigDecimal.ZERO) > 0) {
                    Pagamento pag = new Pagamento();
                    pag.setIdAgendamento(idAgendamento);
                    pag.setData(dto.getDataReserva());
                    pag.setValor(dto.getValorPagamentoInicial());
                    pag.setMetodo(dto.getMetodoPagamento() != null ? dto.getMetodoPagamento() : "PIX");
                    pagamentoDAO.inserir(conn, pag);
                }

                conn.commit();
                return Map.of(
                        "mensagem", "Agendamento e sessão criados com sucesso!",
                        "idAgendamento", idAgendamento,
                        "idSessao", idSessao);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}