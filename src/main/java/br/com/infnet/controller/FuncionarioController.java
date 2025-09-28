package br.com.infnet.controller;

import br.com.infnet.model.Funcionario;
import br.com.infnet.service.FuncionarioService;
import br.com.infnet.view.FuncionarioView;
import io.javalin.Javalin;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class FuncionarioController {
    private final FuncionarioService service = new FuncionarioService();

    public FuncionarioController(Javalin app) {
        // Listar Funcionários
        app.get("/funcionarios", ctx ->
                ctx.html(FuncionarioView.renderList(service.listar())));

        // Formulário para Novo Funcionário
        app.get("/funcionarios/new", ctx ->
                ctx.html(FuncionarioView.renderForm(new HashMap<>())));

        // Adicionar Novo Funcionário
        app.post("/funcionarios", ctx -> {
            String nome = ctx.formParam("nome");
            String cargo = ctx.formParam("cargo");
            service.addFuncionario(nome, cargo);
            ctx.redirect("/funcionarios");
        });

        // Formulário para Editar Funcionário
        app.get("/funcionarios/edit/{id}", ctx -> {
            int id = ctx.pathParamAsClass( "id", Integer.class).get();


            Optional<Funcionario> funcionarioOptional = service.findById(id);

            // Verifica se o Optional contém o objeto
            if (funcionarioOptional.isPresent()) {
                Funcionario funcionario = funcionarioOptional.get();

                Map<String, Object> model = new HashMap<>();
                model.put("id", funcionario.getId());
                model.put("nome", funcionario.getNome());
                model.put("cargo", funcionario.getCargo());
                ctx.html(FuncionarioView.renderForm(model));
            } else {

                ctx.status(404).result( "Funcionário não encontrado");
            }
        });

        // Atualizar Funcionário
        app.post("/funcionarios/edit/{id}", ctx -> {
            int id = ctx.pathParamAsClass("id", Integer.class).get();
            String nome = ctx.formParam("nome");
            String cargo = ctx.formParam("cargo");
            // O Service trata a lógica de 'se o ID não existir, não faz nada'
            service.updateFuncionario(id, nome, cargo);
            ctx.redirect("/funcionarios");
        });

        // Deletar Funcionário
        app.post("/funcionarios/delete/{id}",  ctx -> {
            int id = ctx.pathParamAsClass("id", Integer.class).get();
            // O Service trata a lógica de exclusão
            service.deleteFuncionario(id);
            ctx.redirect("/funcionarios");
        });
    }
}
