package br.unb.estudio.controller;

import br.unb.estudio.dao.SessaoDAO;
import br.unb.estudio.model.Sessao;
import io.javalin.http.Context;

import java.util.Map;

public class SessaoController {
    private final SessaoDAO dao = new SessaoDAO();

    public void listarAgenda(Context ctx) throws Exception {
        ctx.json(dao.listarAgendaView());
    }

    public void criar(Context ctx) throws Exception {
        Sessao s = ctx.bodyAsClass(Sessao.class);
        int id = dao.inserir(s);
        ctx.status(201).json(Map.of("mensagem", "Sessão criada com sucesso", "idSessao", id));
    }

    public void atualizarStatus(Context ctx) throws Exception {
        int id = Integer.parseInt(ctx.pathParam("id"));
        Map<?, ?> body = ctx.bodyAsClass(Map.class);
        String status = String.valueOf(body.get("status"));
        dao.atualizarStatus(id, status);
        ctx.json(Map.of("mensagem", "Status da sessão atualizado"));
    }

    public void excluir(Context ctx) throws Exception {
        int id = Integer.parseInt(ctx.pathParam("id"));
        dao.excluir(id);
        ctx.status(204);
    }

    public void listarSalas(Context ctx) throws Exception {
        ctx.json(dao.listarSalas());
    }

    public void listarSlots(Context ctx) throws Exception {
        ctx.json(dao.listarSlots());
    }
}