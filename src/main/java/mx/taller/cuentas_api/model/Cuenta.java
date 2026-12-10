package mx.taller.cuentas_api.model;


import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;
import mx.taller.cuentas_api.enums.EstatusCuenta;
import mx.taller.cuentas_api.exception.CuentaBloqueadaException;
import mx.taller.cuentas_api.exception.SaldoInsuficienteException;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;
import mx.taller.cuentas_api.util.MontoUtil;


@Getter
public class Cuenta {
    @Setter


    private Long id;
    private String numero;
    private String nombre;
    private BigDecimal saldo;
    private EstatusCuenta estatus;


    //Ciclo 1: crea una cuenta con número, titular y saldo inicial en cero
    public Cuenta(String numero, String nombre, BigDecimal saldoInicial) {
        this.numero = numero;
        crearTitular(nombre);
        if (saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new MontoInvalidoException("El saldo inicial no puede ser negativo");
        }
        this.saldo = saldoInicial;
        this.estatus = EstatusCuenta.ACTIVA;
    }


    //Ciclo 8 R3: saldo insuficiente
    public void cargar(BigDecimal monto) {
        MontoUtil.validarPositivo(monto);
        validarActiva();
        if (saldo.compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente para cargar " + monto);
        }
        saldo = saldo.subtract(monto);

        System.out.println(saldo);
    }

    //Ciclo 2: Crear titular si es null o vacío 
    public void crearTitular(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El titular no puede ser vacío o nulo");
        }
        this.nombre = nombre;
    }


    //Abonar cuenta
    public void abonar(BigDecimal monto) {
        MontoUtil.validarPositivo(monto);
        validarActiva();
        saldo = saldo.add(monto);
    }

    //Validar cuanta activa
    private void validarActiva() {
        if (estatus != EstatusCuenta.ACTIVA) {
            throw new CuentaBloqueadaException("La cuenta no está activa");
        }
    }

    public void bloquear() {
        estatus = EstatusCuenta.BLOQUEADA;
    }

        public void desbloquear() {
        estatus = EstatusCuenta.ACTIVA;
    }


     public void setId(Long id) {
        this.id = id;
    }

     private static void validarTitular(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new DatoInvalidoException("El nombre es obligatorio");
        }
    }

    public void actualizarTitular(String nombre) {
        validarTitular(nombre);
        this.nombre = nombre;
    }
}