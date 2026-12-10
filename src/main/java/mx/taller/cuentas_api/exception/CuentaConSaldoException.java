package mx.taller.cuentas_api.exception;

public class CuentaConSaldoException extends ReglaDeNegocioException {
    public CuentaConSaldoException(String mensaje) {
        super(mensaje);
    }
}
