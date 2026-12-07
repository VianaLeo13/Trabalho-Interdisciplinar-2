package com.example.demo.acceptance;

import static com.example.demo.acceptance.SistemaImplantado.exigir;
import static com.example.demo.acceptance.SistemaImplantado.get;
import static com.example.demo.acceptance.SistemaImplantado.json;
import static com.example.demo.acceptance.SistemaImplantado.post;
import static com.example.demo.acceptance.SistemaImplantado.put;
import static com.example.demo.acceptance.SistemaImplantado.unico;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.demo.acceptance.SistemaImplantado.Resposta;
import com.example.demo.acceptance.SistemaImplantado.Sessao;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * TESTE DE ACEITAÇÃO FUNCIONAL (CA-01)
 *
 * História de usuário: "Como cliente, quero contratar um serviço de uma construtora
 * e acompanhar o andamento da minha obra pelo sistema."
 *
 * Critérios de aceitação:
 *  1. Dado um fornecedor cadastrado que oferece um serviço,
 *  2. quando um cliente se cadastra, entra no sistema e solicita uma obra com esse serviço,
 *  3. e o fornecedor registra o progresso e conclui a obra,
 *  4. então o cliente vê a obra na sua lista, com estado "Concluída" e o progresso registrado.
 */
@DisplayName("Aceitação - CA-01: cliente contrata serviço e acompanha a obra")
class SolicitarObraAT {

    @Test
    @DisplayName("Fluxo ponta a ponta: fornecedor oferece serviço, cliente solicita obra e acompanha a conclusão")
    void clienteSolicitaEAcompanhaObra() {
        String id = unico();

        // Dado um fornecedor que oferece um serviço
        Sessao fornecedor = SistemaImplantado.cadastrarEEntrarComoFornecedor("forn" + id + "@aceite.com", "Forn@123");
        Resposta servico = post("/servico", json("nomeServico", "Construção de muro", "preco", 180.0,
                "unidadeMedida", "m2", "descricao", "Muro de blocos com reboco", "idFornecedor", fornecedor.id()),
                fornecedor.token());
        exigir(servico, 201, "fornecedor cadastra serviço");
        int idServico = servico.json().get("idServico").asInt();

        // Quando um cliente se cadastra, entra e solicita uma obra
        Sessao cliente = SistemaImplantado.cadastrarEEntrarComoCliente("cli" + id + "@aceite.com", "Cli@123");
        Resposta obra = post("/obra", json("nomeObra", "Muro da casa " + id, "dataInicio", "2026-12-01",
                "preco", 9000.0, "areaConstruida", "50m2", "endereco", "Rua Aceitação, 1",
                "observacaoCliente", "Portão lateral", "servico", idServico, "cliente", cliente.id()),
                cliente.token());
        exigir(obra, 201, "cliente solicita obra");
        int idObra = obra.json().get("idObra").asInt();
        assertThat(obra.json().get("estado").asText()).isEqualTo("Em andamento");

        // E o fornecedor registra o progresso e conclui a obra
        exigir(post("/gestaoDeObra", "{\"barraProgresso\": 100.0, \"comentario\": \"Muro entregue\","
                + " \"obra\": {\"idObra\": " + idObra + "}}", fornecedor.token()), 200, "fornecedor registra progresso");
        exigir(put("/obra/" + idObra + "/estado", json("estado", "Concluída"), fornecedor.token()), 204,
                "fornecedor conclui a obra");

        // Então o cliente vê a obra concluída na sua lista, com o progresso registrado
        Resposta lista = get("/obra/cliente/" + cliente.id(), cliente.token());
        exigir(lista, 200, "cliente lista suas obras");
        JsonNode obras = lista.json().get("content");
        assertThat(obras).hasSize(1);
        assertThat(obras.get(0).get("nomeObra").asText()).isEqualTo("Muro da casa " + id);
        assertThat(obras.get(0).get("estado").asText()).isEqualTo("Concluída");

        Resposta progresso = get("/gestaoDeObra/obra/" + idObra, cliente.token());
        exigir(progresso, 200, "cliente consulta o progresso");
        assertThat(progresso.json().get(0).get("comentario").asText()).isEqualTo("Muro entregue");
    }

    @Test
    @DisplayName("Usuário com senha errada não consegue entrar no sistema")
    void senhaErradaNaoEntra() {
        String id = unico();
        SistemaImplantado.cadastrarEEntrarComoCliente("seg" + id + "@aceite.com", "Correta@1");

        Resposta login = post("/cliente/login", json("email", "seg" + id + "@aceite.com", "senha", "errada"), null);

        assertThat(login.status()).isIn(401, 403);
        assertThat(login.corpo()).doesNotContain("token");
    }

    @Test
    @DisplayName("Dados de obras não ficam acessíveis sem autenticação")
    void semTokenNaoAcessa() {
        assertThat(get("/servico", null).status()).isIn(401, 403);
        assertThat(post("/obra", "{}", null).status()).isIn(401, 403);
    }
}
