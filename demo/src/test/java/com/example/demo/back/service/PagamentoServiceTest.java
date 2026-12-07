package com.example.demo.back.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.back.model.Pagamento;
import com.example.demo.back.repositories.PagamentoRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unidade - PagamentoService")
class PagamentoServiceTest {

    @Mock
    private PagamentoRepository pagamentoRepository;

    @InjectMocks
    private PagamentoService pagamentoService;

    private Pagamento pagamento(String numero) {
        Pagamento p = new Pagamento();
        p.setIdPagamento(1);
        p.setNumeroCartao(numero);
        p.setNomeCartao("MARIA SOUZA");
        p.setValidadeCartao("12/30");
        p.setCvv("123");
        return p;
    }

    @Test
    @DisplayName("atualizarPagamento copia todos os dados do cartão")
    void atualizar() {
        Pagamento existente = pagamento("1111");
        when(pagamentoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(pagamentoRepository.save(existente)).thenReturn(existente);

        Pagamento resultado = pagamentoService.atualizarPagamento(1, pagamento("2222"));

        assertThat(resultado.getNumeroCartao()).isEqualTo("2222");
    }

    @Test
    @DisplayName("atualizarPagamento lança exceção para pagamento inexistente")
    void atualizarInexistente() {
        when(pagamentoRepository.findById(9)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pagamentoService.atualizarPagamento(9, pagamento("1")))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("9");
    }

    @Test
    @DisplayName("listar, buscar, salvar e excluir delegam ao repositório")
    void delegacoes() {
        Pagamento p = pagamento("1111");
        when(pagamentoRepository.findAll()).thenReturn(List.of(p));
        when(pagamentoRepository.findById(1)).thenReturn(Optional.of(p));
        when(pagamentoRepository.save(p)).thenReturn(p);

        assertThat(pagamentoService.listarPagamentos()).hasSize(1);
        assertThat(pagamentoService.buscarPagamentoPorId(1)).contains(p);
        assertThat(pagamentoService.salvarPagamento(p)).isSameAs(p);
        pagamentoService.deletarPagamento(1);
        verify(pagamentoRepository).deleteById(1);
    }
}
