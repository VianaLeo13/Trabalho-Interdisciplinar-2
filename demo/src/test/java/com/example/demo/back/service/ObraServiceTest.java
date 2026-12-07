package com.example.demo.back.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.example.demo.back.model.GestaoDeObra;
import com.example.demo.back.model.Obra;
import com.example.demo.back.model.DTOs.UpdateObraDTO;
import com.example.demo.back.repositories.ObraRepository;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unidade - ObraService")
class ObraServiceTest {

    @Mock
    private ObraRepository obraRepository;

    @InjectMocks
    private ObraService obraService;

    private Obra obra;

    @BeforeEach
    void setUp() {
        obra = new Obra();
        obra.setIdObra(1);
        obra.setNomeObra("Casa de praia");
        obra.setPreco(150000.0);
        obra.setDataInicio(LocalDate.of(2026, 1, 10));
        obra.setDataFim(LocalDate.of(2026, 12, 20));
    }

    @Test
    @DisplayName("findById retorna a obra quando ela existe")
    void findByIdRetornaObra() {
        when(obraRepository.findById(1)).thenReturn(Optional.of(obra));

        assertThat(obraService.findById(1)).isSameAs(obra);
    }

    @Test
    @DisplayName("findById lança EntityNotFoundException quando a obra não existe")
    void findByIdLancaExcecao() {
        when(obraRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> obraService.findById(99))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("create delega a persistência ao repositório")
    void createSalvaObra() {
        when(obraRepository.save(obra)).thenReturn(obra);

        assertThat(obraService.create(obra)).isSameAs(obra);
        verify(obraRepository).save(obra);
    }

    @Test
    @DisplayName("updateObraById copia os campos do DTO e mantém dataFim quando ela vem nula")
    void updateObraMantemDataFimQuandoNula() {
        when(obraRepository.findById(1)).thenReturn(Optional.of(obra));
        UpdateObraDTO dto = new UpdateObraDTO("Casa nova", LocalDate.of(2026, 2, 1), null,
                200000.0, "120m2", "Rua A, 10", "Sem pressa", null, null);

        obraService.updateObraById(1, dto);

        assertThat(obra.getNomeObra()).isEqualTo("Casa nova");
        assertThat(obra.getPreco()).isEqualTo(200000.0);
        assertThat(obra.getAreaConstruida()).isEqualTo("120m2");
        assertThat(obra.getEndereco()).isEqualTo("Rua A, 10");
        assertThat(obra.getDataFim()).isEqualTo(LocalDate.of(2026, 12, 20));
        verify(obraRepository).save(obra);
    }

    @Test
    @DisplayName("updateObraById atualiza dataFim quando informada")
    void updateObraAtualizaDataFim() {
        when(obraRepository.findById(1)).thenReturn(Optional.of(obra));
        UpdateObraDTO dto = new UpdateObraDTO("Casa", LocalDate.of(2026, 2, 1), LocalDate.of(2027, 3, 1),
                1.0, "1m2", "Rua B", "obs", null, null);

        obraService.updateObraById(1, dto);

        assertThat(obra.getDataFim()).isEqualTo(LocalDate.of(2027, 3, 1));
    }

    @Test
    @DisplayName("updateEstado altera o estado da obra")
    void updateEstado() {
        when(obraRepository.findById(1)).thenReturn(Optional.of(obra));

        obraService.updateEstado(1, "Concluída");

        assertThat(obra.getEstado()).isEqualTo("Concluída");
        verify(obraRepository).save(obra);
    }

    @Test
    @DisplayName("updateNoPrazo altera o indicador de prazo")
    void updateNoPrazo() {
        when(obraRepository.findById(1)).thenReturn(Optional.of(obra));

        obraService.updateNoPrazo(1, true);

        assertThat(obra.isNoPrazo()).isTrue();
    }

    @Test
    @DisplayName("deleteById lança exceção e não exclui quando a obra não existe")
    void deleteInexistente() {
        when(obraRepository.existsById(5)).thenReturn(false);

        assertThatThrownBy(() -> obraService.deleteById(5)).isInstanceOf(EntityNotFoundException.class);
        verify(obraRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("deleteById desvincula as gestões da obra antes de excluir")
    void deleteDesvinculaGestoes() {
        GestaoDeObra gestao = new GestaoDeObra();
        gestao.setObra(obra);
        obra.getGestaoDeObras().add(gestao);
        when(obraRepository.existsById(1)).thenReturn(true);
        when(obraRepository.findById(1)).thenReturn(Optional.of(obra));

        obraService.deleteById(1);

        assertThat(gestao.getObra()).isNull();
        verify(obraRepository).deleteById(1);
    }

    @Test
    @DisplayName("consultas paginadas por cliente e fornecedor delegam ao repositório")
    void consultasPaginadas() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Obra> pagina = new PageImpl<>(List.of(obra));
        when(obraRepository.findByClienteId(7, pageable)).thenReturn(pagina);
        when(obraRepository.findByFornecedorId(3, pageable)).thenReturn(pagina);
        when(obraRepository.findAll(pageable)).thenReturn(pagina);
        when(obraRepository.findAllByFornecedorId(3)).thenReturn(List.of(obra));

        assertThat(obraService.findByClienteId(7, pageable).getContent()).containsExactly(obra);
        assertThat(obraService.findByFornecedorId(3, pageable).getContent()).containsExactly(obra);
        assertThat(obraService.findAllPageable(pageable).getTotalElements()).isEqualTo(1);
        assertThat(obraService.findByFornecedorIdSemPaginacao(3)).hasSize(1);
    }
}
