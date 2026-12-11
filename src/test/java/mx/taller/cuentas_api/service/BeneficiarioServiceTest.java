package mx.taller.cuentas_api.service;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.taller.cuentas_api.exception.BeneficiarioNoEncontradoException;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.model.Beneficiario;
import mx.taller.cuentas_api.repository.BeneficiarioRepository;
import mx.taller.cuentas_api.service.impl.BeneficiarioServiceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficiarioServiceTest {

    @Mock
    private BeneficiarioRepository repository;

    @InjectMocks
    private BeneficiarioServiceImpl service;

    @Test
    void crearCorrecto() {
        when(repository.save(any(Beneficiario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Beneficiario resultado = service.crear("Mamá", "0123456789");

        assertNotNull(resultado);
        assertEquals("Mamá", resultado.getAlias());
        assertEquals("0123456789", resultado.getNumeroCuentaDestino());
        assertEquals(Boolean.TRUE, resultado.getActivo());

        verify(repository).save(resultado);
    }

    @Test
    void crearConCuentaDestinoInvalida() {
        assertThrows(
            DatoInvalidoException.class,
            () -> service.crear("Mamá", "123456789")
        );

        verifyNoInteractions(repository);
    }

    @Test
    void buscarPorIdCorrecto() {
        Beneficiario beneficiario = new Beneficiario("Mamá", "0123456789");
        beneficiario.setId(1L);

        when(repository.findById(1L))
            .thenReturn(Optional.of(beneficiario));

        Beneficiario resultado = service.buscarPorId(1L);

        assertSame(beneficiario, resultado);
        verify(repository).findById(1L);
    }

    @Test
    void buscarPorIdNoEncontrado() {
        when(repository.findById(99L))
            .thenReturn(Optional.empty());

        assertThrows(
            BeneficiarioNoEncontradoException.class,
            () -> service.buscarPorId(99L)
        );

        verify(repository).findById(99L);
    }
}