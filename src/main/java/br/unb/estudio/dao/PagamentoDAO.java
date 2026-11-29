package br.unb.estudio.dao;

import br.unb.estudio.config.ConnectionFactory;
import br.unb.estudio.model.Pagamento;

import java.sql.*;
import java.sql.Date;
import java.util.*;

public class PagamentoDAO {

    public List<Pagamento> listarPorAgendamento(int idAgendamento) throws SQLException {
        String sql = "SELECT * FROM PAGAMENTO WHERE id_agendamento = ? ORDER BY data DESC";
        List<Pagamento> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAgendamento);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pagamento p = new Pagamento();
                    p.setIdPagamento(rs.getInt("id_pagamento"));
                    p.setIdAgendamento(rs.getInt("id_agendamento"));
                    p.setData(rs.getDate("data").toString());
                    p.setValor(rs.getBigDecimal("valor"));
                    p.setMetodo(rs.getString("metodo"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    public void inserir(Connection conn, Pagamento p) throws SQLException {
        String sql = "INSERT INTO PAGAMENTO (id_agendamento, data, valor, metodo) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdAgendamento());
            ps.setDate(2, Date.valueOf(p.getData()));
            ps.setBigDecimal(3, p.getValor());
            ps.setString(4, p.getMetodo());
            ps.executeUpdate();
        }
    }

    public void inserir(Pagamento p) throws SQLException {
        try (Connection conn = ConnectionFactory.getConnection()) {
            inserir(conn, p);
        }
    }

    public void excluir(int idPagamento) throws SQLException {
        String sql = "DELETE FROM PAGAMENTO WHERE id_pagamento = ?";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPagamento);
            ps.executeUpdate();
        }
    }
}