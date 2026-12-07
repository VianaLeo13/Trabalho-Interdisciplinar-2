package com.example.demo.acceptance;

import static com.example.demo.acceptance.SistemaImplantado.get;
import static com.example.demo.acceptance.SistemaImplantado.json;
import static com.example.demo.acceptance.SistemaImplantado.post;
import static com.example.demo.acceptance.SistemaImplantado.unico;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.demo.acceptance.SistemaImplantado.Resposta;
import com.example.demo.acceptance.SistemaImplantado.Sessao;

/**
 * TESTES DE ACEITAÇÃO NÃO FUNCIONAIS (CA-02 e CA-03)
 *
 * CA-02 Desempenho: o percentil 95 do tempo de resposta das operações mais usadas
 *       (login e listagem de serviços) deve ficar abaixo de 1.500 ms.
 * CA-03 Disponibilidade e rastreabilidade: o sistema implantado deve responder ao
 *       health check como "UP", servir o front-end e informar a versão implantada.
 */
@DisplayName("Aceitação - CA-02/CA-03: requisitos não funcionais")
class RequisitosNaoFuncionaisAT {

    private static final int REPETICOES = 20;
    private static final long LIMITE_P95_MS = 1500;

    @Test
    @DisplayName("CA-02: login e listagem de serviços respondem com p95 < 1,5 s")
    void desempenho() {
        String email = "perf" + unico() + "@aceite.com";
        Sessao f = SistemaImplantado.cadastrarEEntrarComoFornecedor(email, "Perf@123");

        // aquecimento (JIT/conexões) não entra na medição
        for (int i = 0; i < 3; i++) {
            get("/servico", f.token());
        }

        List<Long> tempos = new ArrayList<>();
        for (int i = 0; i < REPETICOES; i++) {
            Resposta login = post("/fornecedor/login", json("emailCorporativo", email, "senhaFornecedor", "Perf@123"),
                    null);
            assertThat(login.status()).isEqualTo(200);
            tempos.add(login.milissegundos());

            Resposta lista = get("/servico?page=0&size=20", f.token());
            assertThat(lista.status()).isEqualTo(200);
            tempos.add(lista.milissegundos());
        }

        Collections.sort(tempos);
        long p95 = tempos.get((int) Math.ceil(tempos.size() * 0.95) - 1);
        System.out.printf("CA-02 desempenho: %d medições, mediana=%d ms, p95=%d ms, máx=%d ms%n",
                tempos.size(), tempos.get(tempos.size() / 2), p95, tempos.get(tempos.size() - 1));
        assertThat(p95).as("p95 do tempo de resposta (ms)").isLessThan(LIMITE_P95_MS);
    }

    @Test
    @DisplayName("CA-03: sistema implantado está saudável")
    void healthCheck() {
        Resposta health = get("/actuator/health", null);

        assertThat(health.status()).isEqualTo(200);
        assertThat(health.json().get("status").asText()).isEqualTo("UP");
    }

    @Test
    @DisplayName("CA-03: front-end é entregue ao usuário pelo mesmo container")
    void frontEndDisponivel() {
        Resposta raiz = get("/", null);
        assertThat(raiz.status()).isBetween(300, 399);

        Resposta home = get("/pages/home.html", null);
        assertThat(home.status()).isEqualTo(200);
        assertThat(home.corpo()).contains("<html");

        assertThat(get("/pages/login.html", null).status()).isEqualTo(200);
    }

    @Test
    @DisplayName("CA-03: versão implantada é rastreável (/actuator/info)")
    void versaoRastreavel() {
        Resposta info = get("/actuator/info", null);

        assertThat(info.status()).isEqualTo(200);
        assertThat(info.json().at("/build/artifact").asText()).isEqualTo("elite-construcoes");
        assertThat(info.json().at("/build/version").asText()).matches("\\d+\\.\\d+\\.\\d+.*");
    }
}
