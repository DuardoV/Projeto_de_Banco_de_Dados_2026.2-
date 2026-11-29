package br.unb.estudio.dao;

import br.unb.estudio.config.ConnectionFactory;
import br.unb.estudio.dto.AgendaSessaoDTO;
import br.unb.estudio.dto.SlotDTO;
import br.unb.estudio.model.Sala;
import br.unb.estudio.model.Sessao;

import java.sql.*;
import java.util.*;

public class SessaoDAO {

    // Consulta a VIEW obrigatória do projeto
    public List<AgendaSessaoDTO> listarAgendaView() throws SQLException {
        String sql = "SELECT * FROM vw_agenda_sessoes ORDER BY data_hora DESC";
        List<AgendaSessaoDTO> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AgendaSessaoDTO dto = new AgendaSessaoDTO();
                dto.setIdSessao(rs.getInt("id_sessao"));
                dto.setDataHora(rs.getTimestamp("data_hora").toLocalDateTime().toString());
                dto.setTipo(rs.getString("tipo"));
                dto.setStatus(rs.getString("status"));
                dto.setEstudio(rs.getString("estudio"));
                dto.setIdSala(rs.getInt("id_sala"));
                dto.setHoraInicio(rs.getTime("hora_inicio").toString().substring(0, 5));
                dto.setHoraFim(rs.getTime("hora_fim").toString().substring(0, 5));
                dto.setIdAgendamento(rs.getInt("id_agendamento"));
                dto.setArtista(rs.getString("artista"));
                dto.setValorTotal(rs.getBigDecimal("valor_total"));
                lista.add(dto);
            }
        }
        return lista;
    }

    public int inserir(Connection conn, Sessao s) throws SQLException {
        String sql = """
                INSERT INTO SESSAO (id_agendamento, id_sala, id_slot, data_hora, tipo, status)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id_sessao
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getIdAgendamento());
            ps.setInt(2, s.getIdSala());
            ps.setInt(3, s.getIdSlot());
            ps.setTimestamp(4, parseTimestamp(s.getDataHora()));
            ps.setString(5, s.getTipo());
            ps.setString(6, s.getStatus());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public int inserir(Sessao s) throws SQLException {
        try (Connection conn = ConnectionFactory.getConnection()) {
            return inserir(conn, s);
        }
    }

    public void vincularEngenheiro(Connection conn, int idSessao, int idEngenheiro) throws SQLException {
        String sql = "INSERT INTO SESSAO_ENGENHEIRO (id_sessao, id_engenheiro) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSessao);
            ps.setInt(2, idEngenheiro);
            ps.executeUpdate();
        }
    }

    public void atualizarStatus(int idSessao, String novoStatus) throws SQLException {
        String sql = "UPDATE SESSAO SET status = ? WHERE id_sessao = ?";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, novoStatus);
            ps.setInt(2, idSessao);
            ps.executeUpdate();
        }
    }

    public void excluir(int idSessao) throws SQLException {
        String sql = "DELETE FROM SESSAO WHERE id_sessao = ?";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSessao);
            ps.executeUpdate();
        }
    }

    public List<Sala> listarSalas() throws SQLException {
        String sql = """
                SELECT s.id_sala, s.capacidade, e.nome AS estudio
                FROM SALA s
                JOIN ESTUDIO e ON e.id_estudio = s.id_estudio
                ORDER BY s.id_sala
                """;
        List<Sala> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Sala(
                        rs.getInt("id_sala"),
                        rs.getInt("capacidade"),
                        rs.getString("estudio")));
            }
        }
        return lista;
    }

    public List<SlotDTO> listarSlots() throws SQLException {
        String sql = "SELECT id_slot, id_sala, hora_inicio, hora_fim FROM HORARIO_SLOT ORDER BY id_sala, hora_inicio";
        List<SlotDTO> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new SlotDTO(
                        rs.getInt("id_slot"),
                        rs.getInt("id_sala"),
                        rs.getTime("hora_inicio").toString().substring(0, 5),
                        rs.getTime("hora_fim").toString().substring(0, 5)));
            }
        }
        return lista;
    }

    private Timestamp parseTimestamp(String dataHora) {
        String formatted = dataHora.trim().replace("T", " ");
        if (formatted.length() == 16) {
            formatted += ":00";
        }
        return Timestamp.valueOf(formatted);
    }
}