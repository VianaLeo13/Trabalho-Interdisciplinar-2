package com.example.demo.integration;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Integração: o front-end empacotado no jar é servido sem autenticação e os
 * endpoints de operação (health/info) estão disponíveis.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Integração - Front-end empacotado e Actuator")
class FrontEndIT {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("raiz redireciona para a página inicial")
    void raizRedireciona() throws Exception {
        mvc.perform(get("/")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pages/home.html"));
    }

    @Test
    @DisplayName("página de login é servida pelo Spring Boot")
    void paginaLogin() throws Exception {
        mvc.perform(get("/pages/login.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ELITE CONSTRU")));
    }

    @Test
    @DisplayName("CSS e JavaScript do front são públicos")
    void assetsPublicos() throws Exception {
        mvc.perform(get("/assets/css/login.css")).andExpect(status().isOk());
        mvc.perform(get("/controller/login.js")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("health check responde UP")
    void health() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
