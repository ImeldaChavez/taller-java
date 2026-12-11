package mx.taller.cuentas_api.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import mx.taller.cuentas_api.model.Beneficiario;

@DataJpaTest
class BeneficiarioRepositoryTest {

	@Autowired
	private BeneficiarioRepository beneficiarioRepository;

	@Autowired
	private TestEntityManager entityManager;

	@Test
	void guardarGeneraIdYConservaEstadoActivo() {
		Beneficiario guardado = beneficiarioRepository.save(new Beneficiario("Mama", "0123456789"));
		entityManager.flush();
		entityManager.clear();

		assertNotNull(guardado.getId());
		Beneficiario recuperado = beneficiarioRepository.findById(guardado.getId()).orElseThrow();
		assertEquals("Mama", recuperado.getAlias());
		assertEquals("0123456789", recuperado.getNumeroCuentaDestino());
		assertEquals(Boolean.TRUE, recuperado.getActivo());
	}

	@Test
	void findByAliasDevuelveSoloCoincidencias() {
		beneficiarioRepository.save(new Beneficiario("Mama", "0123456789"));
		beneficiarioRepository.save(new Beneficiario("Mama", "9876543210"));
		beneficiarioRepository.save(new Beneficiario("Papa", "1234567890"));
		entityManager.flush();
		entityManager.clear();

		var encontrados = beneficiarioRepository.findByAlias("Mama");

		assertEquals(2, encontrados.size());
		assertTrue(encontrados.stream().allMatch(beneficiario -> "Mama".equals(beneficiario.getAlias())));
		assertTrue(beneficiarioRepository.findByAlias("No existe").isEmpty());
	}
}
