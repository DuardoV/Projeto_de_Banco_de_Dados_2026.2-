package br.unb.estudio.dao;

import br.unb.estudio.config.ConnectionFactory;
import br.unb.estudio.model.Agendamento;
import br.unb.estudio.model.Pessoa;

import java.sql.*;
import java.sql.Date;
import java.util.*;

public class AgendamentoDAO {

    public List<Agendamento> listarTodos() throws SQLException {
        String sql = """
                SELECT a.id_agendamento, a.id_artista, pa.nome AS nome_artista,
                       a.id_secretario, ps.nome AS nome_secretario,
                       a.data_reserva, a.valor_total,
                       COALESCE((SELECT SUM(pg.valor) FROM PAGAMENTO pg
                                 WHERE pg.id_agendamento = a.id_agendamento), 0) AS total_pago
                FROM AGENDAMENTO a
                JOIN PESSOA pa ON a.id_artista = pa.id_pessoa
                JOIN PESSOA ps ON a.id_secretario = ps.id_pessoa
                ORDER BY a.id_agendamento DESC
                """;
        List<Agendamento> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Agendamento ag = new Agendamento();
                ag.setIdAgendamento(rs.getInt("id_agendamento"));
                ag.setIdArtista(rs.getInt("id_artista"));
                ag.setNomeArtista(rs.getString("nome_artista"));
                ag.setIdSecretario(rs.getInt("id_secretario"));
                ag.setNomeSecretario(rs.getString("nome_secretario"));
                ag.setDataReserva(rs.getDate("data_reserva").toString());
                ag.setValorTotal(rs.getBigDecimal("valor_total"));
                ag.setTotalPago(rs.getBigDecimal("total_pago"));
                lista.add(ag);
            }
        }
        return lista;
    }

    // Recebe Connection externa para participar da transação multi-tabela no
    // AgendamentoService
    public int inserir(Connection conn, Agendamento a) throws SQLException {
        String sql = """
                INSERT INTO AGENDAMENTO (id_artista, id_secretario, data_reserva, valor_total)
                VALUES (?, ?, ?, ?)
                RETURNING id_agendamento
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getIdArtista());
            ps.setInt(2, a.getIdSecretario());
            ps.setDate(3, Date.valueOf(a.getDataReserva()));
            ps.setBigDecimal(4, a.getValorTotal());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void atualizar(int id, Agendamento a) throws SQLException {
        String sql = "UPDATE AGENDAMENTO SET data_reserva = ?, valor_total = ? WHERE id_agendamento = ?";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(a.getDataReserva()));
            ps.setBigDecimal(2, a.getValorTotal());
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM AGENDAMENTO WHERE id_agendamento = ?";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Pessoa> listarSecretarios() throws SQLException {
        String sql = """
                SELECT p.id_pessoa, p.nome
                FROM PESSOA p
                JOIN SECRETARIO s ON s.id_pessoa = p.id_pessoa
                ORDER BY p.nome
                """;
        return listarPessoasSimples(sql);
    }

    public List<Pessoa> listarEngenheiros() throws SQLException {
        String sql = """
                SELECT p.id_pessoa, p.nome
                FROM PESSOA p
                JOIN ENGENHEIRO_SOM e ON e.id_pessoa = p.id_pessoa
                ORDER BY p.nome
                """;
        return listarPessoasSimples(sql);
    }

    private List<Pessoa> listarPessoasSimples(String sql) throws SQLException {
        List<Pessoa> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Pessoa(
                        rs.getInt("id_pessoa"),
                        rs.getString("nome")));
            }
        }
        return lista;
    }
}