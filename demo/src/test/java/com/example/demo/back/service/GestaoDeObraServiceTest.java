package com.example.demo.back.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.back.model.GestaoDeObra;
import com.example.demo.back.repositories.GestaoDeObraRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unidade - GestaoDeObraService")
class GestaoDeObraServiceTest {

    @Mock
    private GestaoDeObraRepository repository;

    @InjectMocks
    private GestaoDeObraService service;

    @Test
    @DisplayName("findById lança exceção quando a gestão não existe")
    void findByIdInexistente() {
        when(repository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(1)).hasMessageContaining("não encontrada");
    }

    @Test
    @DisplayName("findByObraId retorna o histórico de atualizações da obra")
    void findByObraId() {
        GestaoDeObra g = new GestaoDeObra();
        g.setBarraProgresso(50.0);
        g.setComentario("Fundação concluída");
        when(repository.findByObraId(4)).thenReturn(List.of(g));

        assertThat(service.findByObraId(4)).extracting(GestaoDeObra::getComentario)
                .containsExactly("Fundação concluída");
    }
}
