package mx.taller.cuentas_api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BeneficiarioRequestDto {

	private String alias;
	private String numeroCuentaDestino;
	private Boolean activo;
}
