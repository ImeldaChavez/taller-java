package mx.taller.cuentas_api.service;

import java.util.List;

import mx.taller.cuentas_api.model.Beneficiario;

public interface BeneficiarioService {

	Beneficiario crear(String alias, String numeroCuentaDestino);

	Beneficiario buscarPorId(Long id);

	List<Beneficiario> listar();

	Beneficiario actualizar(Long id, String alias, String numeroCuentaDestino, Boolean activo);

	void eliminar(Long id);
}
