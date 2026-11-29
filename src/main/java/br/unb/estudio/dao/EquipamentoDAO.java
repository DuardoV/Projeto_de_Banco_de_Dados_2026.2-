package br.unb.estudio.dao;

import br.unb.estudio.config.ConnectionFactory;
import br.unb.estudio.model.Equipamento;
import br.unb.estudio.model.Estudio;

import java.sql.*;
import java.util.*;

public class EquipamentoDAO {

    public List<Equipamento> listarTodos() throws SQLException {
        String sql = """
                SELECT eq.id_equipamento, eq.id_estudio, es.nome AS nome_estudio,
                       eq.nome, eq.marca, eq.status
                FROM EQUIPAMENTO eq
                JOIN ESTUDIO es ON eq.id_estudio = es.id_estudio
                ORDER BY eq.id_equipamento
                """;
        List<Equipamento> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Equipamento(
                        rs.getInt("id_equipamento"),
                        rs.getInt("id_estudio"),
                        rs.getString("nome_estudio"),
                        rs.getString("nome"),
                        rs.getString("marca"),
                        rs.getString("status")));
            }
        }
        return lista;
    }

    public List<Estudio> listarEstudios() throws SQLException {
        String sql = "SELECT id_estudio, nome FROM ESTUDIO ORDER BY nome";
        List<Estudio> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Estudio(
                        rs.getInt("id_estudio"),
                        rs.getString("nome")));
            }
        }
        return lista;
    }

    public void inserir(Equipamento eq) throws SQLException {
        String sql = "INSERT INTO EQUIPAMENTO (id_estudio, nome, marca, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eq.getIdEstudio());
            ps.setString(2, eq.getNome());
            ps.setString(3, eq.getMarca());
            ps.setString(4, eq.getStatus());
            ps.executeUpdate();
        }
    }

    public void atualizar(int id, Equipamento eq) throws SQLException {
        String sql = "UPDATE EQUIPAMENTO SET id_estudio = ?, nome = ?, marca = ?, status = ? WHERE id_equipamento = ?";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eq.getIdEstudio());
            ps.setString(2, eq.getNome());
            ps.setString(3, eq.getMarca());
            ps.setString(4, eq.getStatus());
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM EQUIPAMENTO WHERE id_equipamento = ?";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}