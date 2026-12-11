package mx.taller.cuentas_api.exception;

import mx.taller.cuentas_api.exception.RecursoNoEncontradoException;

public class BeneficiarioNoEncontradoException extends RecursoNoEncontradoException{
    public BeneficiarioNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    public BeneficiarioNoEncontradoException(Long id) {
        super("No existe el beneficiario con id " + id);
    }
}
