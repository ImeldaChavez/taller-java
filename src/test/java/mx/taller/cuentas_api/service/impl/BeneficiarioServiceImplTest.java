package mx.taller.cuentas_api.service.impl;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.taller.cuentas_api.exception.BeneficiarioNoEncontradoException;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.model.Beneficiario;
import mx.taller.cuentas_api.repository.BeneficiarioRepository;

@ExtendWith(MockitoExtension.class)
class BeneficiarioServiceImplTest {

    @Mock
    private BeneficiarioRepository beneficiarioRepository;

    @InjectMocks
    private BeneficiarioServiceImpl beneficiarioService;

    @Test
    @DisplayName("crear guarda un beneficiario activo")
    void crearGuardaBeneficiarioActivo() {
        when(beneficiarioRepository.save(any(Beneficiario.class))).thenAnswer(invocation -> {
            Beneficiario beneficiario = invocation.getArgument(0);
            beneficiario.setId(1L);
            return beneficiario;
        });

        Beneficiario resultado = beneficiarioService.crear("Mama", "0123456789");

        assertAll(
                () -> assertEquals(1L, resultado.getId()),
                () -> assertEquals("Mama", resultado.getAlias()),
                () -> assertEquals("0123456789", resultado.getNumeroCuentaDestino()),
                () -> assertEquals(Boolean.TRUE, resultado.getActivo()));
        verify(beneficiarioRepository).save(resultado);
    }

    @DisplayName("crear rechaza un numero de cuenta destino invalido")
    @ValueSource(strings = {"", "123456789", "12345678901", "123456789a", " 1234567890", "1234567890 "})
    void crearRechazaCuentaDestinoInvalida(String numeroCuentaDestino) {
        assertThrows(DatoInvalidoException.class,
                () -> beneficiarioService.crear("Mama", numeroCuentaDestino));
        verify(beneficiarioRepository, never()).save(any(Beneficiario.class));
    }

    @Test
    @DisplayName("buscarPorId devuelve el beneficiario encontrado")
    void buscarPorIdDevuelveBeneficiario() {
        Beneficiario beneficiario = new Beneficiario("Mama", "0123456789");
        when(beneficiarioRepository.findById(1L)).thenReturn(Optional.of(beneficiario));

        assertSame(beneficiario, beneficiarioService.buscarPorId(1L));
    }

    @Test
    @DisplayName("buscarPorId deja pasar la excepcion si no existe")
    void buscarPorIdNoEncontradoLanzaExcepcion() {
        when(beneficiarioRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(BeneficiarioNoEncontradoException.class,
                () -> beneficiarioService.buscarPorId(1L));
    }

    @Test
    @DisplayName("listar devuelve los beneficiarios del repositorio")
    void listarDevuelveBeneficiarios() {
        List<Beneficiario> beneficiarios = List.of(new Beneficiario("Mama", "0123456789"));
        when(beneficiarioRepository.findAll()).thenReturn(beneficiarios);

        assertSame(beneficiarios, beneficiarioService.listar());
    }

    @Test
    @DisplayName("actualizar modifica todos los campos del beneficiario")
    void actualizarModificaTodosLosCampos() {
        Beneficiario beneficiario = new Beneficiario("Mama", "0123456789");
        when(beneficiarioRepository.findById(1L)).thenReturn(Optional.of(beneficiario));
        when(beneficiarioRepository.save(beneficiario)).thenReturn(beneficiario);

        Beneficiario resultado = beneficiarioService.actualizar(1L, "Papa", "9876543210", false);

        assertAll(
                () -> assertSame(beneficiario, resultado),
                () -> assertEquals("Papa", resultado.getAlias()),
                () -> assertEquals("9876543210", resultado.getNumeroCuentaDestino()),
                () -> assertEquals(Boolean.FALSE, resultado.getActivo()));
        verify(beneficiarioRepository).save(beneficiario);
    }

    @Test
    @DisplayName("actualizar rechaza una cuenta invalida sin guardar cambios")
    void actualizarRechazaCuentaInvalidaSinModificarBeneficiario() {
        Beneficiario beneficiario = new Beneficiario("Mama", "0123456789");
        when(beneficiarioRepository.findById(1L)).thenReturn(Optional.of(beneficiario));

        assertThrows(DatoInvalidoException.class,
                () -> beneficiarioService.actualizar(1L, "Papa", "123", false));
        assertEquals("Mama", beneficiario.getAlias());
        verify(beneficiarioRepository, never()).save(any(Beneficiario.class));
    }

    @Test
    @DisplayName("actualizar rechaza un estado activo nulo sin guardar cambios")
    void actualizarRechazaEstadoActivoNuloSinGuardar() {
        Beneficiario beneficiario = new Beneficiario("Mama", "0123456789");
        when(beneficiarioRepository.findById(1L)).thenReturn(Optional.of(beneficiario));

        assertThrows(DatoInvalidoException.class,
                () -> beneficiarioService.actualizar(1L, "Papa", "9876543210", null));
        assertEquals("Mama", beneficiario.getAlias());
        verify(beneficiarioRepository, never()).save(any(Beneficiario.class));
    }

    @Test
    @DisplayName("actualizar deja pasar la excepcion si el beneficiario no existe")
    void actualizarNoEncontradoLanzaExcepcion() {
        when(beneficiarioRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(BeneficiarioNoEncontradoException.class,
                () -> beneficiarioService.actualizar(1L, "Papa", "9876543210", false));
        verify(beneficiarioRepository, never()).save(any(Beneficiario.class));
    }

    @Test
    @DisplayName("eliminar borra un beneficiario existente")
    void eliminarBorraBeneficiarioExistente() {
        when(beneficiarioRepository.findById(1L))
                .thenReturn(Optional.of(new Beneficiario("Mama", "0123456789")));

        beneficiarioService.eliminar(1L);

        verify(beneficiarioRepository).deleteById(1L);
    }

    @Test
    @DisplayName("eliminar deja pasar la excepcion si el beneficiario no existe")
    void eliminarNoEncontradoLanzaExcepcion() {
        when(beneficiarioRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(BeneficiarioNoEncontradoException.class,
                () -> beneficiarioService.eliminar(1L));
        verify(beneficiarioRepository, never()).deleteById(1L);
    }
}