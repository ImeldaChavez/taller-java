package mx.taller.cuentas_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name = "beneficiario")
public class Beneficiario {

    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "alias", length = 100)
    private String alias;

    @Column(name = "numero_cuenta_destino", length = 10, nullable = false)
    private String numeroCuentaDestino;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    public Beneficiario(String alias, String numeroCuentaDestino) {
        this.alias = alias;
        this.numeroCuentaDestino = numeroCuentaDestino;
    }

    public void actualizar(String alias, String numeroCuentaDestino, Boolean activo) {
        this.alias = alias;
        this.numeroCuentaDestino = numeroCuentaDestino;
        this.activo = activo;
    }
}