package com.example.demo.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

import com.example.demo.back.model.Cliente;
import com.example.demo.back.repositories.ClienteRepository;

/**
 * Integração: controller + Spring Security + JWT + JPA (H2).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Integração - Cadastro e autenticação")
class AutenticacaoIT {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ClienteRepository clienteRepository;

    @Test
    @DisplayName("cliente se cadastra, a senha é gravada com BCrypt e o login devolve um JWT")
    void cadastroELoginDeCliente() throws Exception {
        ApiTestHelper api = new ApiTestHelper(mvc);
        api.registrarCliente("joana@teste.com", "senha123");

        Cliente salvo = clienteRepository.findByEmail("joana@teste.com");
        assertThat(salvo).isNotNull();
        assertThat(salvo.getSenha()).startsWith("$2a$").hasSize(60);

        ApiTestHelper.Login login = api.loginCliente("joana@teste.com", "senha123");
        assertThat(login.token()).isNotBlank();
        assertThat(login.id()).isEqualTo(salvo.getId());
    }

    @Test
    @DisplayName("cadastro com e-mail já existente é recusado com 400")
    void cadastroDuplicado() throws Exception {
        ApiTestHelper api = new ApiTestHelper(mvc);
        api.registrarCliente("dup@teste.com", "abc");

        mvc.perform(post("/cliente/register").contentType(MediaType.APPLICATION_JSON)
                .content(ApiTestHelper.json("email", "dup@teste.com", "senha", "abc")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("login com senha errada não autentica")
    void senhaErrada() throws Exception {
        ApiTestHelper api = new ApiTestHelper(mvc);
        api.registrarCliente("erro@teste.com", "certa");

        int status = mvc.perform(post("/cliente/login").contentType(MediaType.APPLICATION_JSON)
                .content(ApiTestHelper.json("email", "erro@teste.com", "senha", "errada")))
                .andReturn().getResponse().getStatus();

        assertThat(status).isIn(401, 403);
    }

    @Test
    @DisplayName("fornecedor se cadastra e faz login com e-mail corporativo")
    void cadastroELoginDeFornecedor() throws Exception {
        ApiTestHelper api = new ApiTestHelper(mvc);
        api.registrarFornecedor("obras@beta.com", "forte123", "11222333000144");

        ApiTestHelper.Login login = api.loginFornecedor("obras@beta.com", "forte123");

        mvc.perform(get("/fornecedor/" + login.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emailCorporativo").value("obras@beta.com"));
    }

    @Test
    @DisplayName("endpoint protegido sem token é bloqueado")
    void endpointProtegidoSemToken() throws Exception {
        mvc.perform(get("/servico")).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("/cliente/tipoUser identifica o usuário a partir do token")
    void tipoUser() throws Exception {
        ApiTestHelper api = new ApiTestHelper(mvc);
        api.registrarCliente("tipo@teste.com", "123");
        ApiTestHelper.Login login = api.loginCliente("tipo@teste.com", "123");

        mvc.perform(post("/cliente/tipoUser").header("Authorization", "Bearer " + login.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(ApiTestHelper.json("token", "Bearer " + login.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("tipo@teste.com"));
    }
}
