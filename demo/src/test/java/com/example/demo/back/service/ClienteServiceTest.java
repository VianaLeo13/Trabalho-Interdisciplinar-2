package com.example.demo.back.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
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
import com.example.demo.back.model.Cliente;
import com.example.demo.back.repositories.ClienteRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unidade - ClienteService")
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente cliente() {
        return new Cliente(1, "Maria Souza", "maria", LocalDate.of(1990, 5, 1), "maria@email.com", "hash");
    }

    @Test
    @DisplayName("findById lança ObjectNotFoundException quando o cliente não existe")
    void findByIdInexistente() {
        when(clienteRepository.findById(42)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.findById(42)).isInstanceOf(ObjectNotFoundException.class);
    }

    @Test
    @DisplayName("update altera somente os campos informados")
    void updateParcial() {
        Cliente existente = cliente();
        when(clienteRepository.findById(1)).thenReturn(Optional.of(existente));
        when(clienteRepository.save(existente)).thenReturn(existente);
        Cliente alteracao = new Cliente(1, null, "maria.s", null, null, null);

        Cliente resultado = clienteService.update(alteracao);

        assertThat(resultado.getNomeUsuario()).isEqualTo("maria.s");
        assertThat(resultado.getNomeCompleto()).isEqualTo("Maria Souza");
        assertThat(resultado.getEmail()).isEqualTo("maria@email.com");
        assertThat(resultado.getSenha()).isEqualTo("hash");
    }

    @Test
    @DisplayName("loadUserByUsername busca pelo e-mail")
    void loadUserByUsername() {
        Cliente c = cliente();
        when(clienteRepository.findByEmail("maria@email.com")).thenReturn(c);

        assertThat(clienteService.loadUserByUsername("maria@email.com").getUsername()).isEqualTo("maria@email.com");
    }

    @Test
    @DisplayName("loadUserByUsername lança UsernameNotFoundException para e-mail desconhecido")
    void loadUserByUsernameInexistente() {
        when(clienteRepository.findByEmail("x@x.com")).thenReturn(null);

        assertThatThrownBy(() -> clienteService.loadUserByUsername("x@x.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    @DisplayName("getUserByToken retorna null para token inválido")
    void tokenInvalido() {
        when(tokenService.validateToken("abc")).thenReturn("");

        assertThat(clienteService.getUserByToken("abc")).isNull();
    }

    @Test
    @DisplayName("getUserByToken retorna o cliente dono do token válido")
    void tokenValido() {
        Cliente c = cliente();
        when(tokenService.validateToken("ok")).thenReturn("maria@email.com");
        when(clienteRepository.findByEmail("maria@email.com")).thenReturn(c);

        assertThat(clienteService.getUserByToken("ok")).isSameAs(c);
    }

    @Test
    @DisplayName("delete remove o cliente encontrado")
    void delete() {
        Cliente c = cliente();
        when(clienteRepository.findById(1)).thenReturn(Optional.of(c));

        clienteService.delete(1);

        verify(clienteRepository).delete(c);
    }
}
