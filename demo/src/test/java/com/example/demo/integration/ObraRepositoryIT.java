package com.example.demo.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import com.example.demo.back.model.Cliente;
import com.example.demo.back.model.Fornecedor;
import com.example.demo.back.model.Obra;
import com.example.demo.back.model.Servico;
import com.example.demo.back.repositories.ObraRepository;
import com.example.demo.back.repositories.ServicoRepository;

/**
 * Integração com o banco: valida as consultas JPQL customizadas dos repositórios.
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Integração - Consultas JPQL dos repositórios")
class ObraRepositoryIT {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private ObraRepository obraRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Test
    @DisplayName("obras são encontradas por fornecedor (via serviço) e por cliente")
    void consultasPorFornecedorECliente() {
        Fornecedor f1 = em.persist(new Fornecedor(null, "1", "F1", "Rua 1", "f1@x.com", "h"));
        Fornecedor f2 = em.persist(new Fornecedor(null, "2", "F2", "Rua 2", "f2@x.com", "h"));
        Servico s1 = em.persist(new Servico("S1", 10.0, "un", "d", f1));
        Servico s2 = em.persist(new Servico("S2", 10.0, "un", "d", f2));
        Cliente c = em.persist(new Cliente(null, "C", "c", LocalDate.of(1999, 1, 1), "c@x.com", "h"));
        em.persist(obra("Obra A", s1, c));
        em.persist(obra("Obra B", s1, c));
        em.persist(obra("Obra C", s2, c));
        em.flush();

        assertThat(obraRepository.findByFornecedorId(f1.getIdFornecedor(), PageRequest.of(0, 10)).getTotalElements())
                .isEqualTo(2);
        assertThat(obraRepository.findAllByFornecedorId(f2.getIdFornecedor()))
                .extracting(Obra::getNomeObra).containsExactly("Obra C");
        assertThat(obraRepository.findByClienteId(c.getId(), PageRequest.of(0, 10)).getTotalElements())
                .isEqualTo(3);
        assertThat(servicoRepository.findByFornecedorId(f1.getIdFornecedor()))
                .extracting(Servico::getNomeServico).containsExactly("S1");
        assertThat(servicoRepository.findByIdServico(s2.getIdServico())).isPresent();
    }

    private Obra obra(String nome, Servico s, Cliente c) {
        Obra o = new Obra();
        o.setNomeObra(nome);
        o.setDataInicio(LocalDate.of(2026, 1, 1));
        o.setPreco(1000.0);
        o.setAreaConstruida("50m2");
        o.setEndereco("Rua X");
        o.setServico(s);
        o.setCliente(c);
        return o;
    }
}
