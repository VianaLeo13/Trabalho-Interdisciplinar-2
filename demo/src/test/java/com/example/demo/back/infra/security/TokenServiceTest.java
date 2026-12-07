package com.example.demo.back.infra.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.demo.back.model.Cliente;
import com.example.demo.back.model.Fornecedor;

@DisplayName("Unidade - TokenService (JWT)")
class TokenServiceTest {

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        ReflectionTestUtils.setField(tokenService, "secret", "segredo-unitario");
    }

    @Test
    @DisplayName("token gerado para cliente é validado e devolve o e-mail")
    void tokenCliente() {
        Cliente c = new Cliente(1, "Ana", "ana", LocalDate.of(2000, 1, 1), "ana@email.com", "hash");

        String token = tokenService.generateToken(c);

        assertThat(token).isNotBlank();
        assertThat(tokenService.validateToken(token)).isEqualTo("ana@email.com");
    }

    @Test
    @DisplayName("token gerado para fornecedor usa o e-mail corporativo")
    void tokenFornecedor() {
        Fornecedor f = new Fornecedor(2, "1", "Alfa", "Rua", "obras@alfa.com", "hash");

        assertThat(tokenService.validateToken(tokenService.generateToken(f))).isEqualTo("obras@alfa.com");
    }

    @Test
    @DisplayName("token malformado é rejeitado (retorna vazio)")
    void tokenInvalido() {
        assertThat(tokenService.validateToken("nao-e-um-jwt")).isEmpty();
    }

    @Test
    @DisplayName("token assinado com outro segredo é rejeitado")
    void outroSegredo() {
        TokenService outro = new TokenService();
        ReflectionTestUtils.setField(outro, "secret", "outro-segredo");
        String tokenDeOutroSistema = outro.generateToken(
                new Cliente(1, "Ana", "ana", null, "ana@email.com", "hash"));

        assertThat(tokenService.validateToken(tokenDeOutroSistema)).isEmpty();
    }
}
