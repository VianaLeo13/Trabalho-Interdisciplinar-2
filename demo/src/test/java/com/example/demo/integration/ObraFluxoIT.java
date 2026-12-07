package com.example.demo.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Integração do fluxo principal: fornecedor oferece serviço, cliente solicita obra,
 * fornecedor atualiza o andamento.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Integração - Fluxo de serviço e obra")
class ObraFluxoIT {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("fornecedor cria serviço, cliente solicita obra e o estado é atualizado")
    void fluxoCompleto() throws Exception {
        ApiTestHelper api = new ApiTestHelper(mvc);

        api.registrarFornecedor("gama@obras.com", "123", "99888777000166");
        ApiTestHelper.Login fornecedor = api.loginFornecedor("gama@obras.com", "123");

        int idServico = api.criarServico(fornecedor, "Alvenaria", 80.0);

        mvc.perform(get("/servico/fornecedor/" + fornecedor.id()).header("Authorization", fornecedor.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomeServico").value("Alvenaria"));

        api.registrarCliente("carlos@cliente.com", "abc");
        ApiTestHelper.Login cliente = api.loginCliente("carlos@cliente.com", "abc");

        int idObra = api.criarObra(cliente, idServico, "Reforma da cozinha");

        mvc.perform(put("/obra/" + idObra + "/estado").header("Authorization", fornecedor.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content(ApiTestHelper.json("estado", "Concluída")))
                .andExpect(status().isNoContent());

        mvc.perform(put("/obra/" + idObra + "/noPrazo").header("Authorization", fornecedor.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"noPrazo\": true}"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/obra/" + idObra).header("Authorization", cliente.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeObra").value("Reforma da cozinha"))
                .andExpect(jsonPath("$.estado").value("Concluída"))
                .andExpect(jsonPath("$.noPrazo").value(true))
                .andExpect(jsonPath("$.idServico").value(idServico));

        mvc.perform(get("/obra/cliente/" + cliente.id()).header("Authorization", cliente.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mvc.perform(get("/obra/fornecedor/" + fornecedor.id()).header("Authorization", fornecedor.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nomeObra").value("Reforma da cozinha"));
    }

    @Test
    @DisplayName("serviço é criado com Location, atualizado parcialmente e excluído")
    void crudServico() throws Exception {
        ApiTestHelper api = new ApiTestHelper(mvc);
        api.registrarFornecedor("delta@obras.com", "123", "55444333000122");
        ApiTestHelper.Login f = api.loginFornecedor("delta@obras.com", "123");

        mvc.perform(post("/servico").header("Authorization", f.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content(ApiTestHelper.json("nomeServico", "Pintura", "preco", 25.0,
                        "unidadeMedida", "m2", "descricao", "Pintura interna", "idFornecedor", f.id())))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));

        int id = api.criarServico(f, "Elétrica", 120.0);

        mvc.perform(put("/servico/" + id).header("Authorization", f.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content(ApiTestHelper.json("preco", 150.0)))
                .andExpect(status().isNoContent());

        mvc.perform(get("/servico/" + id).header("Authorization", f.bearer()))
                .andExpect(jsonPath("$.preco").value(150.0))
                .andExpect(jsonPath("$.nomeServico").value("Elétrica"));

        mvc.perform(delete("/servico/delete/" + id).header("Authorization", f.bearer()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("gestão de obra registra o progresso e pode ser consultada pela obra")
    void gestaoDeObra() throws Exception {
        ApiTestHelper api = new ApiTestHelper(mvc);
        api.registrarFornecedor("eps@obras.com", "123", "12121212000112");
        ApiTestHelper.Login f = api.loginFornecedor("eps@obras.com", "123");
        int idServico = api.criarServico(f, "Telhado", 300.0);
        api.registrarCliente("bia@cliente.com", "abc");
        ApiTestHelper.Login c = api.loginCliente("bia@cliente.com", "abc");
        int idObra = api.criarObra(c, idServico, "Telhado novo");

        mvc.perform(post("/gestaoDeObra").header("Authorization", f.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"barraProgresso\": 40.0, \"comentario\": \"Estrutura montada\", \"obra\": {\"idObra\": "
                        + idObra + "}}"))
                .andExpect(status().isOk());

        mvc.perform(get("/gestaoDeObra/obra/" + idObra))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].comentario").value("Estrutura montada"))
                .andExpect(jsonPath("$[0].barraProgresso").value(40.0));
    }
}
