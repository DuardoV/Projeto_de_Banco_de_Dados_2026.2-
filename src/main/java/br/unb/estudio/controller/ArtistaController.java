package br.unb.estudio.controller;

import br.unb.estudio.dao.ArtistaDAO;
import br.unb.estudio.service.ArtistaService;
import io.javalin.http.Context;
import io.javalin.http.UploadedFile;

import java.util.Map;

public class ArtistaController {
    private final ArtistaService service = new ArtistaService();

    public void listar(Context ctx) throws Exception {
        ctx.json(service.listarTodos());
    }

    public void criar(Context ctx) throws Exception {
        String nome = ctx.formParam("nome");
        String telefone = ctx.formParam("telefone");
        String email = ctx.formParam("email");
        UploadedFile file = ctx.uploadedFile("foto");
        byte[] foto = (file != null) ? file.content().readAllBytes() : null;
        String contentType = (file != null) ? file.contentType() : null;

        service.cadastrar(nome, telefone, email, foto, contentType);
        ctx.status(201).json(Map.of("mensagem", "Artista cadastrado com sucesso"));
    }

    public void atualizar(Context ctx) throws Exception {
        int id = Integer.parseInt(ctx.pathParam("id"));
        String nome = ctx.formParam("nome");
        String telefone = ctx.formParam("telefone");
        String email = ctx.formParam("email");
        UploadedFile file = ctx.uploadedFile("foto");
        byte[] foto = (file != null) ? file.content().readAllBytes() : null;
        String contentType = (file != null) ? file.contentType() : null;

        service.atualizar(id, nome, telefone, email, foto, contentType);
        ctx.json(Map.of("mensagem", "Artista atualizado com sucesso"));
    }

    public void excluir(Context ctx) throws Exception {
        int id = Integer.parseInt(ctx.pathParam("id"));
        service.excluir(id);
        ctx.status(204);
    }

    public void buscarFoto(Context ctx) throws Exception {
        int id = Integer.parseInt(ctx.pathParam("id"));
        ArtistaDAO.FotoBinaria foto = service.buscarFoto(id);
        if (foto == null || foto.bytes() == null) {
            ctx.status(404);
            return;
        }
        String contentType = (foto.contentType() != null && !foto.contentType().isBlank())
                ? foto.contentType()
                : "image/jpeg";
        ctx.contentType(contentType).result(foto.bytes());
    }
}