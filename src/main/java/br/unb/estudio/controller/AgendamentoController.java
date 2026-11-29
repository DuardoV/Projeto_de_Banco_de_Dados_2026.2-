package br.unb.estudio.controller;

import br.unb.estudio.dao.AgendamentoDAO;
import br.unb.estudio.dao.PagamentoDAO;
import br.unb.estudio.dto.AgendamentoCompletoDTO;
import br.unb.estudio.model.Agendamento;
import br.unb.estudio.model.Pagamento;
import br.unb.estudio.service.AgendamentoService;
import io.javalin.http.Context;

import java.util.Map;

public class AgendamentoController {
    private final AgendamentoDAO agendamentoDAO = new AgendamentoDAO();
    private final PagamentoDAO pagamentoDAO = new PagamentoDAO();
    private final AgendamentoService service = new AgendamentoService();

    public void listar(Context ctx) throws Exception {
        ctx.json(agendamentoDAO.listarTodos());
    }

    public void criarCompleto(Context ctx) throws Exception {
        AgendamentoCompletoDTO dto = ctx.bodyAsClass(AgendamentoCompletoDTO.class);
        ctx.status(201).json(service.criarAgendamentoCompleto(dto));
    }

    public void atualizar(Context ctx) throws Exception {
        int id = Integer.parseInt(ctx.pathParam("id"));
        Agendamento ag = ctx.bodyAsClass(Agendamento.class);
        agendamentoDAO.atualizar(id, ag);
        ctx.json(Map.of("mensagem", "Agendamento atualizado com sucesso"));
    }

    public void excluir(Context ctx) throws Exception {
        int id = Integer.parseInt(ctx.pathParam("id"));
        agendamentoDAO.excluir(id);
        ctx.status(204);
    }

    public void listarPagamentos(Context ctx) throws Exception {
        int idAgendamento = Integer.parseInt(ctx.pathParam("id"));
        ctx.json(pagamentoDAO.listarPorAgendamento(idAgendamento));
    }

    public void registrarPagamento(Context ctx) throws Exception {
        Pagamento pag = ctx.bodyAsClass(Pagamento.class);
        pagamentoDAO.inserir(pag);
        ctx.status(201).json(Map.of("mensagem", "Pagamento registrado com sucesso"));
    }

    public void excluirPagamento(Context ctx) throws Exception {
        int id = Integer.parseInt(ctx.pathParam("id"));
        pagamentoDAO.excluir(id);
        ctx.status(204);
    }

    public void listarSecretarios(Context ctx) throws Exception {
        ctx.json(agendamentoDAO.listarSecretarios());
    }

    public void listarEngenheiros(Context ctx) throws Exception {
        ctx.json(agendamentoDAO.listarEngenheiros());
    }
}