package mx.taller.cuentas_api.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import mx.taller.cuentas_api.exception.BeneficiarioNoEncontradoException;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.model.Beneficiario;
import mx.taller.cuentas_api.repository.BeneficiarioRepository;
import mx.taller.cuentas_api.service.BeneficiarioService;

@Service
public class BeneficiarioServiceImpl implements BeneficiarioService {

	private final BeneficiarioRepository beneficiarioRepository;

	public BeneficiarioServiceImpl(BeneficiarioRepository beneficiarioRepository) {
		this.beneficiarioRepository = beneficiarioRepository;
	}

	@Override
	public Beneficiario crear(String alias, String numeroCuentaDestino) {
		validarNumeroCuentaDestino(numeroCuentaDestino);
		return beneficiarioRepository.save(new Beneficiario(alias, numeroCuentaDestino));
	}

	@Override
	public Beneficiario buscarPorId(Long id) {
		return beneficiarioRepository.findById(id)
				.orElseThrow(() -> new BeneficiarioNoEncontradoException(id));
	}

	@Override
	public List<Beneficiario> listar() {
		return beneficiarioRepository.findAll();
	}

	@Override
	public Beneficiario actualizar(Long id, String alias, String numeroCuentaDestino, Boolean activo) {
		Beneficiario beneficiario = buscarPorId(id);
		validarNumeroCuentaDestino(numeroCuentaDestino);
		if (activo == null) {
			throw new DatoInvalidoException("El estado activo es obligatorio");
		}
		beneficiario.actualizar(alias, numeroCuentaDestino, activo);
		return beneficiarioRepository.save(beneficiario);
	}

	@Override
	public void eliminar(Long id) {
		buscarPorId(id);
		beneficiarioRepository.deleteById(id);
	}

	private void validarNumeroCuentaDestino(String numeroCuentaDestino) {
		if (numeroCuentaDestino == null || !numeroCuentaDestino.matches("\\d{10}")) {
			throw new DatoInvalidoException("El numero de cuenta destino debe tener exactamente 10 digitos");
		}
	}
}
