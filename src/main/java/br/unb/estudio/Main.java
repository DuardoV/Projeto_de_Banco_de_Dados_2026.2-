package br.unb.estudio;

import br.unb.estudio.config.ConnectionFactory;
import br.unb.estudio.controller.*;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

import java.sql.SQLException;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        // Garante que as variáveis de conexão existam antes de abrir a porta HTTP
        ConnectionFactory.validarConfiguracao();

        ArtistaController artistaCtrl = new ArtistaController();
        EquipamentoController equipamentoCtrl = new EquipamentoController();
        AgendamentoController agendamentoCtrl = new AgendamentoController();
        SessaoController sessaoCtrl = new SessaoController();

        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/public", Location.CLASSPATH);
        });

        // Expõe ao frontend apenas erros esperados de regra/integridade (trigger, FK,
        // check, unique)
        app.exception(SQLException.class, (e, ctx) -> {
            String state = e.getSQLState() != null ? e.getSQLState() : "";
            boolean erroDeRegra = state.equals("P0001")
                    || state.startsWith("23")
                    || state.startsWith("22");

            if (erroDeRegra) {
                ctx.status(400).json(Map.of("erro", e.getMessage()));
            } else {
                System.err.println("Erro interno SQL [" + state + "]: " + e.getMessage());
                ctx.status(500).json(Map.of("erro", "Erro interno ao acessar o banco de dados."));
            }
        });

        app.exception(IllegalArgumentException.class, (e, ctx) -> ctx.status(400).json(Map.of("erro", e.getMessage())));

        // Artistas (procedure + binário BYTEA)
        app.get("/api/artistas", artistaCtrl::listar);
        app.post("/api/artistas", artistaCtrl::criar);
        app.put("/api/artistas/{id}", artistaCtrl::atualizar);
        app.delete("/api/artistas/{id}", artistaCtrl::excluir);
        app.get("/api/artistas/{id}/foto", artistaCtrl::buscarFoto);

        // Equipamentos e estúdios
        app.get("/api/equipamentos", equipamentoCtrl::listar);
        app.post("/api/equipamentos", equipamentoCtrl::criar);
        app.put("/api/equipamentos/{id}", equipamentoCtrl::atualizar);
        app.delete("/api/equipamentos/{id}", equipamentoCtrl::excluir);
        app.get("/api/estudios", equipamentoCtrl::listarEstudios);

        // Agendamentos (multi-tabela) e pagamentos
        app.get("/api/agendamentos", agendamentoCtrl::listar);
        app.post("/api/agendamentos/completo", agendamentoCtrl::criarCompleto);
        app.put("/api/agendamentos/{id}", agendamentoCtrl::atualizar);
        app.delete("/api/agendamentos/{id}", agendamentoCtrl::excluir);
        app.get("/api/agendamentos/{id}/pagamentos", agendamentoCtrl::listarPagamentos);
        app.post("/api/pagamentos", agendamentoCtrl::registrarPagamento);
        app.delete("/api/pagamentos/{id}", agendamentoCtrl::excluirPagamento);

        // Sessões (view vw_agenda_sessoes + trigger)
        app.get("/api/sessoes/agenda", sessaoCtrl::listarAgenda);
        app.post("/api/sessoes", sessaoCtrl::criar);
        app.patch("/api/sessoes/{id}/status", sessaoCtrl::atualizarStatus);
        app.delete("/api/sessoes/{id}", sessaoCtrl::excluir);

        // Rotas auxiliares para preencher os <select> no frontend
        app.get("/api/aux/secretarios", agendamentoCtrl::listarSecretarios);
        app.get("/api/aux/engenheiros", agendamentoCtrl::listarEngenheiros);
        app.get("/api/aux/salas", sessaoCtrl::listarSalas);
        app.get("/api/aux/slots", sessaoCtrl::listarSlots);

        app.start(8081);
        System.out.println("Servidor rodando em http://localhost:8081");
    }
}