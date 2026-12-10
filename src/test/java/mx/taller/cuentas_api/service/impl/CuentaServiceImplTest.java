package mx.taller.cuentas_api.service.impl;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.taller.cuentas_api.exception.CuentaConSaldoException;
import mx.taller.cuentas_api.exception.CuentaNoEncontradaException;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.repository.CuentaRepository;
import mx.taller.cuentas_api.service.NumeroCuentaService;

/**
 * Material base del módulo 6: esqueleto vacío. Aquí van las anotaciones de
 * Mockito, los dobles de prueba y cada prueba, una a la vez y antes de su código.
 */

@ExtendWith(MockitoExtension.class)
class CuentaServiceImplTest {

    @Mock 
    private CuentaRepository cuentaRepository;

    @Mock 
    private NumeroCuentaService numeroCuentaService;

    @InjectMocks 
    private CuentaServiceImpl cuentaService;


    //Cuenta guardada
    private static Cuenta cuentaGuardada(Long id, String saldo) {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal(saldo));
        cuenta.setId(id);
        return cuenta;
    }

    @Test 
    @DisplayName ("P1. Abrir y guardar la cuenta")
    public void abrirCuentaYGuardar(){
        when(numeroCuentaService.siguiente()).thenReturn("10000000");
        when(cuentaRepository.save(any(Cuenta.class)))
        .thenAnswer((invocation)->{
            Cuenta c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        Cuenta cuenta = 
            cuentaService.abrir("Hugo", new BigDecimal("100.00"));

            //assert
            assertAll(
                () -> assertEquals(1L, cuenta.getId()),
                () -> assertEquals("10000000", cuenta.getNumero())

            );

            verify(numeroCuentaService, times(1)).siguiente();
            verify(cuentaRepository).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P2: consultar debe devolver la cuenta encontrada por id")
    void consultarDevuelveCuentaExistente() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        cuenta.setId(1L);

        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        Cuenta resultado = cuentaService.consultar(1L);

        assertSame(cuenta, resultado);
    }

    @Test 
    @DisplayName ("P3: Consultar con findByID vacio lanza exception")
    void consultarConFindByIddVacio(){
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(CuentaNoEncontradaException.class, () -> cuentaService.consultar(99L));
    }


    @Test 
    @DisplayName ("P4: Lista de dos cuentas")
    void listarDevuelveListasDeCuentas(){
        Cuenta c1 = new Cuenta("1000000000", "Ana Lopez", new BigDecimal("100.00"));
        c1.setId(1L);
        Cuenta c2 = new Cuenta("1000000001", "Pedro Gomez", new BigDecimal("200.00"));
        c2.setId(2L);
        when(cuentaRepository.findAll()).thenReturn(List.of(c1, c2));

        List<Cuenta> resultado = cuentaService.listar();

        assertEquals(2, resultado.size());
    }

     @Test
    @DisplayName("P5 (R5): actualizarTitular de una cuenta inexistente no guarda nada")
    void actualizarTitularCuentaInexistenteNoGuarda() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CuentaNoEncontradaException.class,
                () -> cuentaService.actualizarTitular(99L, "Ana María López"));
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P6: actualizarTitular cambia el titular y guarda la cuenta")
    void actualizarTitularCambiaYGuarda() {
        Cuenta guardada = cuentaGuardada(1L, "100.00");
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(guardada));
        when(cuentaRepository.save(guardada)).thenReturn(guardada);

        Cuenta actualizada = cuentaService.actualizarTitular(1L, "Ana María López");

        assertEquals("Ana María López", actualizada.getNombre());
        verify(cuentaRepository).save(guardada);
    }

    @Test
    @DisplayName("P7 (R5): cerrar una cuenta inexistente no borra nada")
    void cerrarCuentaInexistenteNoBorra() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CuentaNoEncontradaException.class, () -> cuentaService.cerrar(99L));
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P8: cerrar una cuenta con saldo cero la borra")
    void cerrarCuentaSinSaldoLaBorra() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuentaGuardada(1L, "0.00")));

        cuentaService.cerrar(1L);

        verify(cuentaRepository).deleteById(1L);
    }

    @Test
    @DisplayName("P9 (R6): cerrar una cuenta con saldo lanza CuentaConSaldoException y no la borra")
    void cerrarCuentaConSaldoNoLaBorra() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuentaGuardada(1L, "100.00")));

        assertThrows(CuentaConSaldoException.class, () -> cuentaService.cerrar(1L));
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P10: si el repositorio falla al borrar, la excepción llega a quien llamó (nace en verde: protege)")
    void cerrarPropagaLaFallaDelRepositorio() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuentaGuardada(1L, "0.00")));
        doThrow(new IllegalStateException("Falla del almacenamiento")).when(cuentaRepository).deleteById(1L);

        assertThrows(IllegalStateException.class, () -> cuentaService.cerrar(1L));
    }
}