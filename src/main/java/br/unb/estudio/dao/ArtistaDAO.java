package br.unb.estudio.dao;

import br.unb.estudio.config.ConnectionFactory;
import br.unb.estudio.model.Artista;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ArtistaDAO {

    public record FotoBinaria(byte[] bytes, String contentType) {
    }

    public List<Artista> listarTodos() throws SQLException {
        String sql = """
                SELECT p.id_pessoa, p.nome, p.telefone, p.email, (p.foto IS NOT NULL) AS tem_foto
                FROM ARTISTA a
                JOIN PESSOA p ON p.id_pessoa = a.id_pessoa
                ORDER BY p.id_pessoa
                """;
        List<Artista> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Artista(
                        rs.getInt("id_pessoa"),
                        rs.getString("nome"),
                        rs.getString("telefone"),
                        rs.getString("email"),
                        rs.getBoolean("tem_foto")));
            }
        }
        return lista;
    }

    // Invoca a PROCEDURE sp_cadastrar_artista (PESSOA + ARTISTA + BYTEA)
    public void cadastrarViaProcedure(String nome, String telefone, String email, byte[] foto, String fotoTipo)
            throws SQLException {
        String sql = "CALL sp_cadastrar_artista(?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setString(2, telefone);
            ps.setString(3, email);
            if (foto != null && foto.length > 0) {
                ps.setBytes(4, foto);
                ps.setString(5, fotoTipo);
            } else {
                ps.setNull(4, Types.BINARY);
                ps.setNull(5, Types.VARCHAR);
            }
            ps.execute();
        }
    }

    public void atualizar(int id, String nome, String telefone, String email, byte[] foto, String fotoTipo)
            throws SQLException {
        boolean atualizaFoto = foto != null && foto.length > 0;
        String sql = atualizaFoto
                ? "UPDATE PESSOA SET nome = ?, telefone = ?, email = ?, foto = ?, foto_tipo = ? WHERE id_pessoa = ?"
                : "UPDATE PESSOA SET nome = ?, telefone = ?, email = ? WHERE id_pessoa = ?";

        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setString(2, telefone);
            ps.setString(3, email);
            if (atualizaFoto) {
                ps.setBytes(4, foto);
                ps.setString(5, fotoTipo);
                ps.setInt(6, id);
            } else {
                ps.setInt(4, id);
            }
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        // ON DELETE CASCADE remove ARTISTA; se houver AGENDAMENTO, PostgreSQL bloqueia
        // (FK)
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement("DELETE FROM PESSOA WHERE id_pessoa = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public FotoBinaria buscarFoto(int id) throws SQLException {
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn
                        .prepareStatement("SELECT foto, foto_tipo FROM PESSOA WHERE id_pessoa = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getBytes("foto") != null) {
                    return new FotoBinaria(rs.getBytes("foto"), rs.getString("foto_tipo"));
                }
            }
        }
        return null;
    }
}