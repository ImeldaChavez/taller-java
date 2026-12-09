package mx.taller.cuentas_api.exception;

public class CuentaBloqueadaException extends ReglaDeNegocioException {
        public CuentaBloqueadaException(String mensaje) {
        super(mensaje);
    }
}
