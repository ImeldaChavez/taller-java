package mx.taller.cuentas_api.exception;

/**
 * DatoInvalidoException
 */
public class DatoInvalidoException extends ReglaDeNegocioException{
    public DatoInvalidoException(String message) {
        super(message);
    }
}
