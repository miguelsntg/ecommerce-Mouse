package br.unitins.tp1.resource;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.UsuarioSimplesDTO;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.Matchers.empty;

@QuarkusTest
public class ListaDesejoResourceTest {

    private String login(String email, String senha) {
        return given()
            .contentType(ContentType.JSON)
            .body(new LoginDTO(email, senha))
            .when()
                .post("/auth/login")
            .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    @Test
    public void testListar() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .get("/lista-desejos")
            .then()
                .statusCode(200)
                .body("modelo", hasItem("X6"));
    }

    @Test
    public void testAdicionar() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .post("/lista-desejos/1")
            .then()
                .statusCode(201)
                .body("id", equalTo(1))
                .body("modelo", equalTo("G203"))
                .body("marca", equalTo("Logitech"));

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .get("/lista-desejos")
            .then()
                .statusCode(200)
                .body("modelo", hasItem("G203"));
    }

    @Test
    public void testAdicionarDuplicado() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .post("/lista-desejos/2")
            .then()
                .statusCode(201);

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .post("/lista-desejos/2")
            .then()
                .statusCode(400);
    }

    @Test
    public void testRemover() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .post("/lista-desejos/3")
            .then()
                .statusCode(201);

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .delete("/lista-desejos/3")
            .then()
                .statusCode(204);

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .get("/lista-desejos")
            .then()
                .statusCode(200)
                .body("modelo", not(hasItem("M650")));

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .delete("/lista-desejos/3")
            .then()
                .statusCode(404);
    }

    @Test
    public void testAdicionarProdutoInexistente() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .post("/lista-desejos/99999")
            .then()
                .statusCode(404);
    }

    @Test
    public void testRemoverProdutoInexistente() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .delete("/lista-desejos/99999")
            .then()
                .statusCode(404);
    }

    @Test
    public void testSemToken() {
        given().when().get("/lista-desejos").then().statusCode(401);
        given().when().post("/lista-desejos/1").then().statusCode(401);
        given().when().delete("/lista-desejos/1").then().statusCode(401);
    }

    @Test
    public void testComAdmin() {
        String tokenAdmin = login("admin@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + tokenAdmin)
            .when()
                .get("/lista-desejos")
            .then()
                .statusCode(403);
    }

    @Test
    public void testIsolamentoEntreClientes() {
        given()
            .contentType(ContentType.JSON)
            .body(new UsuarioSimplesDTO("Cliente Desejos", "cliente.desejos@teste.com", "123456"))
            .when()
                .post("/usuarios")
            .then()
                .statusCode(201);

        String tokenOutro = login("cliente.desejos@teste.com", "123456");

        given()
            .header("Authorization", "Bearer " + tokenOutro)
            .when()
                .get("/lista-desejos")
            .then()
                .statusCode(200)
                .body("$", empty());
    }
}
