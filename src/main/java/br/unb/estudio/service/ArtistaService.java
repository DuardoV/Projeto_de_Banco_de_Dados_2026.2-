package br.unb.estudio.service;

import br.unb.estudio.dao.ArtistaDAO;
import br.unb.estudio.model.Artista;

import java.sql.SQLException;
import java.util.List;

public class ArtistaService {
    private final ArtistaDAO dao = new ArtistaDAO();

    public List<Artista> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public void cadastrar(String nome, String telefone, String email, byte[] foto, String contentType)
            throws SQLException {
        if (nome == null || nome.isBlank() || email == null || email.isBlank()) {
            throw new IllegalArgumentException("Nome e e-mail são obrigatórios.");
        }
        dao.cadastrarViaProcedure(nome.trim(), telefone.trim(), email.trim(), foto, contentType);
    }

    public void atualizar(int id, String nome, String telefone, String email, byte[] foto, String contentType)
            throws SQLException {
        dao.atualizar(id, nome.trim(), telefone.trim(), email.trim(), foto, contentType);
    }

    public void excluir(int id) throws SQLException {
        dao.excluir(id);
    }

    public ArtistaDAO.FotoBinaria buscarFoto(int id) throws SQLException {
        return dao.buscarFoto(id);
    }
}