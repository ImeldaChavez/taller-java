package mx.taller.cuentas_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.taller.cuentas_api.model.Beneficiario;

public interface BeneficiarioRepository extends JpaRepository<Beneficiario, Long> {

	List<Beneficiario> findByAlias(String alias);
}
