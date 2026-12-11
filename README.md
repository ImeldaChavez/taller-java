# Taller Java Full Practice

Esta carpeta es tu espacio de trabajo durante el taller. En el módulo 2 la convertirás
en tu repositorio de GitHub (`taller-java`, rama `main`).

## Cómo está organizada

- `ejercicios/Mnn-.../`: el material de cada módulo. Te lo entrega tu instructor al inicio
  de la sesión como `taller-java-Mnn.zip`; descomprímelo dentro de esta carpeta.
- `trabajo/cuentas-api/`: tu proyecto, que generas en el módulo 3 y extiendes hasta el 10.

## Al cerrar cada módulo

    git add .
    git commit -m "Cierra módulo NN"
    git tag mNN
    git push
    git push origin mNN

Los tags van sin prefijo: `m02`, `m03`, …, `m09` y `m10-final`.

Prueba

## Beneficiarios

La API sigue el mismo patron de capas que Cuenta. El servicio valida que
`numeroCuentaDestino` contenga exactamente 10 digitos y crea cada beneficiario
con `activo: true`. Una cuenta destino invalida devuelve **400** mediante
`DatoInvalidoException`; un beneficiario inexistente devuelve **404**.

| Peticion | Respuesta |
| --- | --- |
| `GET /beneficiarios` | 200 y lista |
| `GET /beneficiarios/{id}` | 200 y beneficiario, o 404 |
| `POST /beneficiarios` | 201 y `Location: /beneficiarios/{id}`, o 400 |
| `PUT /beneficiarios/{id}` | 200 y beneficiario actualizado, 400 para datos invalidos, o 404 |
| `DELETE /beneficiarios/{id}` | 204 sin cuerpo, o 404 |

POST recibe `alias` y `numeroCuentaDestino`. PUT recibe tambien `activo`.
Se usa `/beneficiarios/{id}` en Location, corrigiendo la errata del enunciado.
La carpeta Beneficiarios de la [coleccion Postman](postman/cuentas-api.postman_collection.json)
se ejecuta en orden y guarda automaticamente el id creado. Hereda la
autenticacion basica de la coleccion.

Las pruebas Mockito del servicio se escribieron y ejecutaron antes de implementar
el servicio. Tambien hay pruebas JPA de `findByAlias` y pruebas HTTP del CRUD,
incluidos los errores 400 y 404. Para ejecutarlas en macOS con Java 21:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
mvn clean test
```
