package br.unitins.tp1.resource;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.MarcaDTO;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;

@QuarkusTest
public class AuthResourceTest {

    private String login(String email, String senha) {
        return given()
            .contentType(ContentType.JSON)
            .body(new LoginDTO(email, senha))
            .when()
                .post("/auth/login")
            .then()
                .statusCode(200)
                .body("token", notNullValue())
                .extract()
                .path("token");
    }

    @Test
    public void testLoginValidoAdmin() {
        login("admin@mouse.com", "123456");
    }

    @Test
    public void testLoginValidoCliente() {
        login("cliente@mouse.com", "123456");
    }

    @Test
    public void testLoginSenhaErrada() {
        given()
            .contentType(ContentType.JSON)
            .body(new LoginDTO("admin@mouse.com", "senhaErrada"))
            .when()
                .post("/auth/login")
            .then()
                .statusCode(401);
    }

    @Test
    public void testEscritaMarcaSemToken() {
        MarcaDTO dto = new MarcaDTO("Marca Sem Token", "Brasil");

        given()
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/marcas")
            .then()
                .statusCode(401);
    }

    @Test
    public void testEscritaMarcaComCliente() {
        String tokenCliente = login("cliente@mouse.com", "123456");
        MarcaDTO dto = new MarcaDTO("Marca Cliente", "Brasil");

        given()
            .header("Authorization", "Bearer " + tokenCliente)
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/marcas")
            .then()
                .statusCode(403);
    }

    @Test
    public void testEscritaMarcaComAdmin() {
        String tokenAdmin = login("admin@mouse.com", "123456");
        MarcaDTO dto = new MarcaDTO("Marca Admin", "Brasil");

        given()
            .header("Authorization", "Bearer " + tokenAdmin)
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/marcas")
            .then()
                .statusCode(201)
                .body("id", notNullValue());
    }
}
