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

import com.example.demo.back.model.Servico;
import com.example.demo.back.model.DTOs.UpdateServiceDTO;
import com.example.demo.back.repositories.ServicoRepository;
import com.example.demo.back.service.exceptions.ObjectNotFoundException;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unidade - ServicoService")
class ServicoServiceTest {

    @Mock
    private ServicoRepository servicoRepository;

    @InjectMocks
    private ServicoService servicoService;

    private Servico servico() {
        Servico s = new Servico("Reboco", 35.0, "m2", "Reboco de paredes internas", null);
        s.setIdServico(10);
        return s;
    }

    @Test
    @DisplayName("findById lança ObjectNotFoundException (HTTP 404) quando não existe")
    void findByIdInexistente() {
        when(servicoRepository.findById(10)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoService.findById(10))
                .isInstanceOf(ObjectNotFoundException.class)
                .hasMessageContaining("10");
    }

    @Test
    @DisplayName("updateServiceById altera apenas os campos informados")
    void updateParcial() {
        Servico existente = servico();
        when(servicoRepository.findById(10)).thenReturn(Optional.of(existente));
        when(servicoRepository.save(existente)).thenReturn(existente);

        Servico resultado = servicoService.updateServiceById(10, new UpdateServiceDTO(null, 40.0, null, null));

        assertThat(resultado.getPreco()).isEqualTo(40.0);
        assertThat(resultado.getNomeServico()).isEqualTo("Reboco");
        assertThat(resultado.getUnidadeMedida()).isEqualTo("m2");
    }

    @Test
    @DisplayName("updateServiceById lança exceção para serviço inexistente")
    void updateInexistente() {
        when(servicoRepository.findById(77)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoService.updateServiceById(77, new UpdateServiceDTO("x", 1.0, "un", "d")))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("findByFornecedorId e deleteById delegam ao repositório")
    void delegacoes() {
        when(servicoRepository.findByFornecedorId(3)).thenReturn(List.of(servico()));

        assertThat(servicoService.findByFornecedorId(3)).hasSize(1);
        servicoService.deleteById(10);
        verify(servicoRepository).deleteById(10);
    }
}
