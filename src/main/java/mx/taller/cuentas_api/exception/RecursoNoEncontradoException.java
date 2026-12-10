package mx.taller.cuentas_api.exception;

public class RecursoNoEncontradoException extends ReglaDeNegocioException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}