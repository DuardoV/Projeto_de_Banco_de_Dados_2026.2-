package br.unb.estudio.controller;

import br.unb.estudio.dao.EquipamentoDAO;
import br.unb.estudio.model.Equipamento;
import io.javalin.http.Context;

import java.util.Map;

public class EquipamentoController {
    private final EquipamentoDAO dao = new EquipamentoDAO();

    public void listar(Context ctx) throws Exception {
        ctx.json(dao.listarTodos());
    }

    public void listarEstudios(Context ctx) throws Exception {
        ctx.json(dao.listarEstudios());
    }

    public void criar(Context ctx) throws Exception {
        Equipamento eq = ctx.bodyAsClass(Equipamento.class);
        dao.inserir(eq);
        ctx.status(201).json(Map.of("mensagem", "Equipamento cadastrado com sucesso"));
    }

    public void atualizar(Context ctx) throws Exception {
        int id = Integer.parseInt(ctx.pathParam("id"));
        Equipamento eq = ctx.bodyAsClass(Equipamento.class);
        dao.atualizar(id, eq);
        ctx.json(Map.of("mensagem", "Equipamento atualizado com sucesso"));
    }

    public void excluir(Context ctx) throws Exception {
        int id = Integer.parseInt(ctx.pathParam("id"));
        dao.excluir(id);
        ctx.status(204);
    }
}