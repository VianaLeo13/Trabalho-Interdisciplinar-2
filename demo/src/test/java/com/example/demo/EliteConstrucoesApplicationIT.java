package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Teste de integração: garante que o contexto Spring completo (JPA, segurança,
 * controllers) sobe com o banco H2 do perfil "test".
 */
@SpringBootTest(classes = EliteConstrucoesApplication.class)
@ActiveProfiles("test")
class EliteConstrucoesApplicationIT {

	@Test
	void contextLoads() {
	}

}
