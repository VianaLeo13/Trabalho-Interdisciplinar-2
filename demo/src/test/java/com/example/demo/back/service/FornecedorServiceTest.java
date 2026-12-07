package com.example.demo.back.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.hibernate.ObjectNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.example.demo.back.infra.security.TokenService;
import com.example.demo.back.model.Fornecedor;
import com.example.demo.back.repositories.FornecedorRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unidade - FornecedorService")
class FornecedorServiceTest {

    @Mock
    private FornecedorRepository fornecedorRepository;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private FornecedorService fornecedorService;

    private Fornecedor fornecedor() {
        return new Fornecedor(3, "12345678000199", "Construtora Alfa", "Av. Central, 100",
                "contato@alfa.com", "hash");
    }

    @Test
    @DisplayName("findById lança exceção quando o fornecedor não existe")
    void findByIdInexistente() {
        when(fornecedorRepository.findById(3)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fornecedorService.findById(3)).isInstanceOf(ObjectNotFoundException.class);
    }

    @Test
    @DisplayName("update altera somente os campos não nulos")
    void updateParcial() {
        Fornecedor existente = fornecedor();
        when(fornecedorRepository.findById(3)).thenReturn(Optional.of(existente));
        when(fornecedorRepository.save(existente)).thenReturn(existente);
        Fornecedor alteracao = new Fornecedor(3, null, null, "Rua Nova, 5", null, null);

        Fornecedor resultado = fornecedorService.update(alteracao);

        assertThat(resultado.getEndereco()).isEqualTo("Rua Nova, 5");
        assertThat(resultado.getNomeFornecedor()).isEqualTo("Construtora Alfa");
        assertThat(resultado.getCnpj()).isEqualTo("12345678000199");
    }

    @Test
    @DisplayName("loadUserByUsername lança exceção para e-mail desconhecido")
    void loadUserInexistente() {
        when(fornecedorRepository.findByEmailCorporativo("nao@existe.com")).thenReturn(null);

        assertThatThrownBy(() -> fornecedorService.loadUserByUsername("nao@existe.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    @DisplayName("getUserByToken resolve o fornecedor pelo e-mail do token")
    void getUserByToken() {
        Fornecedor f = fornecedor();
        when(tokenService.validateToken("tk")).thenReturn("contato@alfa.com");
        when(fornecedorRepository.findByEmailCorporativo("contato@alfa.com")).thenReturn(f);

        assertThat(fornecedorService.getUserByToken("tk")).isSameAs(f);
    }

    @Test
    @DisplayName("Fornecedor expõe e-mail e senha como credenciais do Spring Security")
    void credenciais() {
        Fornecedor f = fornecedor();

        assertThat(f.getUsername()).isEqualTo("contato@alfa.com");
        assertThat(f.getPassword()).isEqualTo("hash");
        assertThat(f.isEnabled()).isTrue();
        assertThat(f.getAuthorities()).isEmpty();
    }
}
