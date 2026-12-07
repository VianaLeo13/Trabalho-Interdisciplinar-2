package com.example.demo.acceptance;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Cliente HTTP "caixa-preta" para os testes de aceitação.
 * Fala com o sistema real já implantado (container Docker + MySQL), na URL
 * informada pela propriedade de sistema {@code acceptance.baseUrl}.
 */
final class SistemaImplantado {

    static final String BASE_URL = System.getProperty("acceptance.baseUrl", "http://localhost:8080");
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    record Resposta(int status, String corpo, long milissegundos) {
        JsonNode json() {
            try {
                return MAPPER.readTree(corpo);
            } catch (IOException e) {
                throw new IllegalStateException("Resposta não é JSON: " + corpo, e);
            }
        }
    }

    record Sessao(String token, int id) {
    }

    private SistemaImplantado() {
    }

    /** Sufixo único para que cada execução use e-mails/CNPJs novos no banco persistente. */
    static String unico() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    /** CNPJ fictício de 14 dígitos, diferente a cada chamada (coluna é UNIQUE). */
    static String cnpjUnico() {
        long n = java.util.concurrent.ThreadLocalRandom.current().nextLong(10_000_000_000_000L, 99_999_999_999_999L);
        return Long.toString(n);
    }

    static String json(Object... chaveValor) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        for (int i = 0; i < chaveValor.length; i += 2) {
            mapa.put((String) chaveValor[i], chaveValor[i + 1]);
        }
        try {
            return MAPPER.writeValueAsString(mapa);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    static Resposta get(String caminho, String token) {
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(BASE_URL + caminho)).GET();
        return enviar(req, token);
    }

    static Resposta post(String caminho, String corpo, String token) {
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(BASE_URL + caminho))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corpo));
        return enviar(req, token);
    }

    static Resposta put(String caminho, String corpo, String token) {
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(BASE_URL + caminho))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(corpo));
        return enviar(req, token);
    }

    private static Resposta enviar(HttpRequest.Builder req, String token) {
        if (token != null) {
            req.header("Authorization", "Bearer " + token);
        }
        req.timeout(Duration.ofSeconds(30));
        long inicio = System.nanoTime();
        try {
            HttpResponse<String> r = HTTP.send(req.build(), HttpResponse.BodyHandlers.ofString());
            long ms = (System.nanoTime() - inicio) / 1_000_000;
            return new Resposta(r.statusCode(), r.body(), ms);
        } catch (IOException e) {
            throw new IllegalStateException("Sistema indisponível em " + BASE_URL, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    // ---- Passos de negócio reutilizados pelos cenários ----

    static Sessao cadastrarEEntrarComoFornecedor(String email, String senha) {
        Resposta cadastro = post("/fornecedor/register", json("emailCorporativo", email, "senhaFornecedor", senha,
                "nomeFornecedor", "Construtora Aceitação", "cnpj", cnpjUnico(),
                "endereco", "Av. do Contorno, 500"), null);
        exigir(cadastro, 200, "cadastro do fornecedor");
        Resposta login = post("/fornecedor/login", json("emailCorporativo", email, "senhaFornecedor", senha), null);
        exigir(login, 200, "login do fornecedor");
        return new Sessao(login.json().get("token").asText(), login.json().get("id").asInt());
    }

    static Sessao cadastrarEEntrarComoCliente(String email, String senha) {
        Resposta cadastro = post("/cliente/register", json("email", email, "senha", senha,
                "nomeCompleto", "Cliente Aceitação", "nomeUsuario", "cliente" + unico(),
                "dataNascimento", "1992-07-20"), null);
        exigir(cadastro, 200, "cadastro do cliente");
        Resposta login = post("/cliente/login", json("email", email, "senha", senha), null);
        exigir(login, 200, "login do cliente");
        return new Sessao(login.json().get("token").asText(), login.json().get("id").asInt());
    }

    static void exigir(Resposta r, int esperado, String passo) {
        if (r.status() != esperado) {
            throw new AssertionError("Passo '" + passo + "' retornou HTTP " + r.status()
                    + " (esperado " + esperado + "): " + r.corpo());
        }
    }
}
