package com.example.demo.back.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Unidade - Modelo Cliente / Obra")
class ClienteTest {

    @Test
    @DisplayName("Cliente usa o e-mail como username e a senha como password")
    void credenciais() {
        Cliente c = new Cliente(1, "Ana", "ana", LocalDate.of(2000, 1, 1), "ana@email.com", "hash");

        assertThat(c.getUsername()).isEqualTo("ana@email.com");
        assertThat(c.getPassword()).isEqualTo("hash");
        assertThat(c.isAccountNonExpired()).isTrue();
        assertThat(c.isAccountNonLocked()).isTrue();
        assertThat(c.isCredentialsNonExpired()).isTrue();
        assertThat(c.getAuthorities()).isEmpty();
    }

    @Test
    @DisplayName("Obra nova começa 'Em andamento', fora do prazo e sem observação")
    void valoresPadraoObra() {
        Obra o = new Obra();

        assertThat(o.getEstado()).isEqualTo("Em andamento");
        assertThat(o.isNoPrazo()).isFalse();
        assertThat(o.getObservacaoCliente()).isEqualTo("Sem observação");
        assertThat(o.getIdServico()).isNull();
    }

    @Test
    @DisplayName("Obra expõe o id do serviço associado")
    void idServico() {
        Servico s = new Servico("Pintura", 20.0, "m2", "Pintura externa", null);
        s.setIdServico(8);
        Obra o = new Obra();
        o.setServico(s);

        assertThat(o.getIdServico()).isEqualTo(8);
    }
}
