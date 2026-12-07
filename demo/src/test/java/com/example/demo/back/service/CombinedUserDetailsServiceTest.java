package com.example.demo.back.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.example.demo.back.model.Fornecedor;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unidade - CombinedUserDetailsService")
class CombinedUserDetailsServiceTest {

    @Mock
    private CustomClienteDetailsService clienteDetailsService;

    @Mock
    private CustomFornecedorDetailsService fornecedorDetailsService;

    @InjectMocks
    private CombinedUserDetailsService combined;

    @Test
    @DisplayName("quando o e-mail não é de cliente, procura entre os fornecedores")
    void fallbackParaFornecedor() {
        Fornecedor f = new Fornecedor(1, "1", "Alfa", "Rua", "f@alfa.com", "hash");
        when(clienteDetailsService.loadUserByUsername("f@alfa.com"))
                .thenThrow(new UsernameNotFoundException("não é cliente"));
        when(fornecedorDetailsService.loadUserByUsername("f@alfa.com"))
                .thenReturn(new CustomFornecedorDetails(f));

        assertThat(combined.loadUserByUsername("f@alfa.com").getUsername()).isEqualTo("f@alfa.com");
    }

    @Test
    @DisplayName("lança UsernameNotFoundException quando não é cliente nem fornecedor")
    void naoEncontrado() {
        when(clienteDetailsService.loadUserByUsername("x@x.com"))
                .thenThrow(new UsernameNotFoundException("x"));
        when(fornecedorDetailsService.loadUserByUsername("x@x.com"))
                .thenThrow(new UsernameNotFoundException("x"));

        assertThatThrownBy(() -> combined.loadUserByUsername("x@x.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
