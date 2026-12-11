package mx.taller.cuentas_api.resurce;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import mx.taller.cuentas_api.repository.BeneficiarioRepository;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:beneficiarios-http")
class BeneficiarioResourceTest {

    @LocalServerPort
    private int port;

    @Autowired
    private BeneficiarioRepository beneficiarioRepository;

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final JsonMapper mapper = JsonMapper.builder().build();

    @BeforeEach
    void limpiarBeneficiarios() {
        beneficiarioRepository.deleteAll();
    }

    @Test
    void crudRespondeConEstadosCuerposYLocationEsperados() throws Exception {
        var listaVacia = enviar("GET", "/beneficiarios", null);
        assertEquals(200, listaVacia.statusCode());
        assertEquals(0, mapper.readTree(listaVacia.body()).size());

        var creado = enviar("POST", "/beneficiarios",
                "{\"alias\":\"Mama\",\"numeroCuentaDestino\":\"0123456789\",\"activo\":false}");
        assertEquals(201, creado.statusCode());
        var beneficiario = mapper.readTree(creado.body());
        String ruta = "/beneficiarios/" + beneficiario.get("id").asLong();
        assertEquals(ruta, URI.create(creado.headers().firstValue("Location").orElseThrow()).getPath());
        assertEquals("Mama", beneficiario.get("alias").asString());
        assertEquals("0123456789", beneficiario.get("numeroCuentaDestino").asString());
        assertTrue(beneficiario.get("activo").asBoolean());

        var encontrado = enviar("GET", ruta, null);
        assertEquals(200, encontrado.statusCode());
        assertEquals(beneficiario, mapper.readTree(encontrado.body()));
        var lista = enviar("GET", "/beneficiarios", null);
        assertEquals(200, lista.statusCode());
        assertEquals(1, mapper.readTree(lista.body()).size());

        var invalido = enviar("PUT", ruta,
                "{\"alias\":\"Papa\",\"numeroCuentaDestino\":\"123\",\"activo\":false}");
        assertEquals(400, invalido.statusCode());
        assertEquals(beneficiario, mapper.readTree(enviar("GET", ruta, null).body()));

        var actualizado = enviar("PUT", ruta,
                "{\"alias\":\"Papa\",\"numeroCuentaDestino\":\"9876543210\",\"activo\":false}");
        assertEquals(200, actualizado.statusCode());
        var datos = mapper.readTree(actualizado.body());
        assertEquals("Papa", datos.get("alias").asString());
        assertEquals("9876543210", datos.get("numeroCuentaDestino").asString());
        assertEquals(false, datos.get("activo").asBoolean());
        assertEquals(datos, mapper.readTree(enviar("GET", ruta, null).body()));

        var eliminado = enviar("DELETE", ruta, null);
        assertEquals(204, eliminado.statusCode());
        assertEquals("", eliminado.body());
        assertEquals(404, enviar("GET", ruta, null).statusCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "\"\"", "\"123456789\"", "\"12345678901\"", "\"123456789a\""})
    void crearCuentaDestinoInvalidaResponde400(String numero) throws Exception {
        var respuesta = enviar("POST", "/beneficiarios",
                "{\"alias\":\"Mama\",\"numeroCuentaDestino\":" + numero + "}");

        assertEquals(400, respuesta.statusCode());
        assertEquals(0, beneficiarioRepository.count());
    }

    @ParameterizedTest
    @ValueSource(strings = {"GET", "PUT", "DELETE"})
    void beneficiarioNoEncontradoResponde404(String metodo) throws Exception {
        String cuerpo = "PUT".equals(metodo)
                ? "{\"alias\":\"Mama\",\"numeroCuentaDestino\":\"0123456789\",\"activo\":true}"
                : null;

        assertEquals(404, enviar(metodo, "/beneficiarios/999999", cuerpo).statusCode());
    }

    private HttpResponse<String> enviar(String metodo, String ruta, String cuerpo) throws Exception {
        String credenciales = Base64.getEncoder()
                .encodeToString("taller:taller123".getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + ruta))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Basic " + credenciales)
                .header("Content-Type", "application/json")
                .method(metodo, cuerpo == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(cuerpo))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}