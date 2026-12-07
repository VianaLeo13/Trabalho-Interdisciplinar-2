package com.example.demo.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Operações repetidas nos testes de integração (cadastro, login, criação de serviço e obra).
 */
class ApiTestHelper {

    static final ObjectMapper MAPPER = new ObjectMapper();

    record Login(String token, int id) {
        String bearer() {
            return "Bearer " + token;
        }
    }

    private final MockMvc mvc;

    ApiTestHelper(MockMvc mvc) {
        this.mvc = mvc;
    }

    static String json(Object... chaveValor) throws Exception {
        Map<String, Object> mapa = new LinkedHashMap<>();
        for (int i = 0; i < chaveValor.length; i += 2) {
            mapa.put((String) chaveValor[i], chaveValor[i + 1]);
        }
        return MAPPER.writeValueAsString(mapa);
    }

    void registrarCliente(String email, String senha) throws Exception {
        mvc.perform(post("/cliente/register").contentType(MediaType.APPLICATION_JSON)
                .content(json("email", email, "senha", senha, "nomeCompleto", "Cliente Teste",
                        "nomeUsuario", email.split("@")[0], "dataNascimento", "1995-03-15")))
                .andExpect(status().isOk());
    }

    void registrarFornecedor(String email, String senha, String cnpj) throws Exception {
        mvc.perform(post("/fornecedor/register").contentType(MediaType.APPLICATION_JSON)
                .content(json("emailCorporativo", email, "senhaFornecedor", senha,
                        "nomeFornecedor", "Construtora Teste", "cnpj", cnpj, "endereco", "Av. Brasil, 1000")))
                .andExpect(status().isOk());
    }

    Login loginCliente(String email, String senha) throws Exception {
        return login("/cliente/login", json("email", email, "senha", senha));
    }

    Login loginFornecedor(String email, String senha) throws Exception {
        return login("/fornecedor/login", json("emailCorporativo", email, "senhaFornecedor", senha));
    }

    private Login login(String url, String corpo) throws Exception {
        String resposta = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = MAPPER.readTree(resposta);
        return new Login(node.get("token").asText(), node.get("id").asInt());
    }

    int criarServico(Login fornecedor, String nome, double preco) throws Exception {
        String resposta = mvc.perform(post("/servico").header("Authorization", fornecedor.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("nomeServico", nome, "preco", preco, "unidadeMedida", "m2",
                        "descricao", "Serviço de " + nome, "idFornecedor", fornecedor.id())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return MAPPER.readTree(resposta).get("idServico").asInt();
    }

    int criarObra(Login cliente, int idServico, String nome) throws Exception {
        String resposta = mvc.perform(post("/obra").header("Authorization", cliente.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("nomeObra", nome, "dataInicio", "2026-03-01", "preco", 25000.0,
                        "areaConstruida", "30m2", "endereco", "Rua das Flores, 42",
                        "observacaoCliente", "Prefiro manhãs", "servico", idServico, "cliente", cliente.id())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return MAPPER.readTree(resposta).get("idObra").asInt();
    }
}
