package mx.taller.cuentas_api.model;


import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


import java.math.BigDecimal;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import mx.taller.cuentas_api.exception.SaldoInsuficienteException;
import mx.taller.cuentas_api.enums.EstatusCuenta;
import mx.taller.cuentas_api.exception.CuentaBloqueadaException;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;




public class CuentaTest {
    private Cuenta cuenta;


    @BeforeEach
    public void preparar() {
        cuenta = new Cuenta("1000000000", "Imelda",  new BigDecimal("100.00"));
    }

    //Verifica que el saldo de la cuenta sea el esperado
    private void assertSaldo(String esperado) {
        assertEquals(0, new BigDecimal(esperado).compareTo(cuenta.getSaldo()),
                "Saldo esperado " + esperado + " y llegó " + cuenta.getSaldo());
    }

    @Test
    @DisplayName("Ciclo 1: guarda el número de cuenta, titular y saldo inicial y su ID es null")
    public void crearCreada() {
        //Guarda número de cuenta, titular y saldo inicial para futuras verificaciones
        String numero = cuenta.getNumero();
        String nombre = cuenta.getNombre();
        BigDecimal saldo = cuenta.getSaldo();   

        org.junit.jupiter.api.Assertions.assertAll(
                () -> assertEquals("1000000000", numero),
                () -> assertEquals("Imelda", nombre),
            () -> assertEquals(0, saldo.compareTo(new BigDecimal("100.00")))
        );
    }


    @Test
    @DisplayName("Ciclo 8 R3: saldo insuficiente")
    public void cargarMasQueElSaldoEsInsuficiente() {
        assertThrows(
                SaldoInsuficienteException.class,
            () -> cuenta.cargar(new BigDecimal("100.01")));


        assertEquals(0, cuenta.getSaldo().compareTo(new BigDecimal("100.00")));
    }

    @Test 
    @DisplayName("Ciclo 2:Titular vacio o nullo para dato invalido")
    //Verifica cunado el titular es vacío o nulo
    public void titularVacioNull() {
        assertThrows(
                DatoInvalidoException.class,
                () -> new Cuenta("1000000000", "  ", new BigDecimal("0.00"))
        );

        assertThrows(
                DatoInvalidoException.class,
                () -> new Cuenta("1000000000", null, new BigDecimal("0.00"))
        );
    }


    @Test
    @DisplayName("Ciclo 3 (R1): el saldo inicial negativo es un monto inválido")
    void saldoInicialNegativoEsInvalido() {
        assertThrows(MontoInvalidoException.class,
                () -> new Cuenta("1000000001", "Imelda", new BigDecimal("-0.01")));
    }


    @Test
    @DisplayName("Ciclo 4: abonar suma el monto al saldo")
    void abonarSumaAlSaldo() {
        cuenta.abonar(new BigDecimal("50.00"));

        assertSaldo("150.00");
    }


    @Test
    @DisplayName("Ciclo 5 (R2): abonar cero o un monto negativo es inválido")
    void abonarMontoNoPositivoEsInvalido() {
        assertAll(
                () -> assertThrows(MontoInvalidoException.class, () -> cuenta.abonar(BigDecimal.ZERO)),
                () -> assertThrows(MontoInvalidoException.class, () -> cuenta.abonar(new BigDecimal("-5"))));
        assertSaldo("100.00");
    }


    @Test
    @DisplayName("Ciclo 6: cargar resta el monto del saldo")
    void cargarRestaDelSaldo() {
        cuenta.cargar(new BigDecimal("30.00"));
        System.out.println("Saldo después de cargar: " + cuenta.getSaldo());

        assertSaldo("70.00");
    }

    @Test
    @DisplayName("Ciclo 7 (R2): cargar cero o un monto negativo es inválido")
    void cargarMontoNoPositivoEsInvalido() {
        assertAll(
                () -> assertThrows(MontoInvalidoException.class, () -> cuenta.cargar(BigDecimal.ZERO)),
                () -> assertThrows(MontoInvalidoException.class, () -> cuenta.cargar(new BigDecimal("-5"))));
        assertSaldo("100.00");
    }


    @Test
    @DisplayName("Ciclo 9: toda cuenta nueva nace ACTIVA")
    void cuentaNuevaNaceActiva() {
        assertEquals(EstatusCuenta.ACTIVA, cuenta.getEstatus());
    }


    @Test
    @DisplayName("Ciclo 10: bloquear deja la cuenta BLOQUEADA")
    void bloquearDejaLaCuentaBloqueada() {
        cuenta.bloquear();

        assertEquals(EstatusCuenta.BLOQUEADA, cuenta.getEstatus());
    }

    @Test
    @DisplayName("Ciclo 11: desbloquear devuelve la cuenta a ACTIVA")
    void desbloquearDevuelveLaCuentaAActiva() {
        cuenta.bloquear();
        cuenta.desbloquear();

        assertEquals(EstatusCuenta.ACTIVA, cuenta.getEstatus());
    }

    @Test
    @DisplayName("Ciclo 12 (R4): una cuenta bloqueada no acepta abonos")
    void cuentaBloqueadaNoAceptaAbonos() {
        cuenta.bloquear();

        assertThrows(CuentaBloqueadaException.class, () -> cuenta.abonar(new BigDecimal("10.00")));
        assertSaldo("100.00");
    }

    @Test
    @DisplayName("Ciclo 13 (R4): una cuenta bloqueada no acepta cargos")
    void cuentaBloqueadaNoAceptaCargos() {
        cuenta.bloquear();

        assertThrows(CuentaBloqueadaException.class, () -> cuenta.cargar(new BigDecimal("10.00")));
        assertSaldo("100.00");
    }


    @Test
    @DisplayName("Ciclo 14: actualizar titular de cuenta")
    void actualizarTitularCambiaElTitular() {
        cuenta.actualizarTitular("Ana María López");

        assertEquals("Ana María López", cuenta.getNombre());
    }

    @Test
    @DisplayName("Ciclo 15 (R1): actualizar titular, y rechazar un titular vacío o nulo, no lo cambia")
    void actualizarTitularVacioEsInvalido() {
        assertAll(
                () -> assertThrows(DatoInvalidoException.class, () -> cuenta.actualizarTitular("  ")),
                () -> assertThrows(DatoInvalidoException.class, () -> cuenta.actualizarTitular(null)));
        assertEquals("Imelda", cuenta.getNombre());
    }

}