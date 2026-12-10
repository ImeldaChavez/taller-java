package mx.taller.cuentas_api.repository;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import java.math.BigDecimal;
import mx.taller.cuentas_api.model.Cuenta;

@DataJpaTest
public class CuentaRepositoryTest {

    private final CuentaRepository rep;
    private final TestEntityManager em;

    @Autowired
    public CuentaRepositoryTest(
            CuentaRepository rep,
            TestEntityManager em) {
        this.rep = rep;
        this.em = em;
    }

    //Guardar
    @Test
    @DisplayName("Guardar: al guardar una cuenta nueva, su id ya no es null")
    void guardar() {
        Cuenta cuenta = new Cuenta("12345", "Imelda", new BigDecimal("100.00"));
        Cuenta guardada = rep.save(cuenta);
        assertNotNull(guardada.getId());
    }


    //Buscar por Id
    @Test
    @DisplayName("Buscar por Id: que al buscar por id devuelva la cuenta con su número, titular, saldo y estatus")
    void buscarPorId() {
        Cuenta cuenta = new Cuenta("12345", "Juan", new BigDecimal("150.00"));
        Cuenta guardada = rep.save(cuenta);
        em.flush();
        var id = guardada.getId();
        em.clear();

        Cuenta recuperada = rep.findById(id).orElseThrow();
        assertNotNull(recuperada.getId());
        assertNotNull(recuperada.getNumero());
        assertNotNull(recuperada.getNombre());
        assertNotNull(recuperada.getSaldo());
        assertNotNull(recuperada.getEstatus());
    }


    //Busca por campo derivado 
    @Test 
    @DisplayName("Buscar por campo derivado: que al buscar por campo encuentre una cuenta existente y devuelva vacío con un número que no existe")
    void buscarCampoDerivado(){
        Cuenta cuenta = new Cuenta("12345", "Pedro", new BigDecimal("200.00"));
        rep.save(cuenta);
        em.flush();
        em.clear();

        var encontrada = rep.findByNumero("12345");
        assertNotNull(encontrada);

        var noEncontrada = rep.findByNumero("99999");
        assertTrue(encontrada.isPresent());
        assertTrue(noEncontrada.isEmpty());
    }


    //Eliminar 
    @Test
    @DisplayName("Eliminar: que despues de deleteById devuelve vacío")
    void eliminar(){
        Cuenta cuenta = new Cuenta("12345", "Luis", new BigDecimal("300.00"));
        Cuenta guardada = rep.save(cuenta);
        em.flush();
        em.clear();

        var id = guardada.getId();
        rep.deleteById(id);
        em.flush();
        em.clear();

        var eliminada = rep.findById(id);
        assertTrue(eliminada.isEmpty());
    }
}