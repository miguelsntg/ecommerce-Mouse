package br.unitins.tp1.resource;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.EnderecoClienteDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.UsuarioSimplesDTO;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.notNullValue;

@QuarkusTest
public class EnderecoClienteResourceTest {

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
    public void testListarEnderecos() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .get("/clientes/me/enderecos")
            .then()
                .statusCode(200)
                .body("$", notNullValue())
                .body("logradouro", hasItem("Quadra 104 Sul"));
    }

    @Test
    public void testListarEnderecosSemToken() {
        given()
            .when()
                .get("/clientes/me/enderecos")
            .then()
                .statusCode(401);
    }

    @Test
    public void testListarEnderecosComAdmin() {
        String tokenAdmin = login("admin@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + tokenAdmin)
            .when()
                .get("/clientes/me/enderecos")
            .then()
                .statusCode(403);
    }

    @Test
    public void testInserirEndereco() {
        String token = login("cliente@mouse.com", "123456");
        EnderecoClienteDTO dto = new EnderecoClienteDTO(
            "77002000",
            "Avenida JK",
            "500",
            "Sala 3",
            "Centro",
            "Palmas",
            "to"
        );

        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/clientes/me/enderecos")
            .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("logradouro", equalTo("Avenida JK"))
                .body("estado", equalTo("TO"));
    }

    @Test
    public void testInserirEnderecoInvalido() {
        String token = login("cliente@mouse.com", "123456");
        EnderecoClienteDTO dto = new EnderecoClienteDTO(
            "123",
            "",
            "",
            null,
            "",
            "",
            "TOC"
        );

        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/clientes/me/enderecos")
            .then()
                .statusCode(400);
    }

    @Test
    public void testAtualizarEndereco() {
        String token = login("cliente@mouse.com", "123456");
        EnderecoClienteDTO inicial = new EnderecoClienteDTO(
            "77003000",
            "Rua Inicial",
            "10",
            null,
            "Sul",
            "Palmas",
            "TO"
        );

        Integer id = given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(inicial)
            .when()
                .post("/clientes/me/enderecos")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        EnderecoClienteDTO atualizado = new EnderecoClienteDTO(
            "77003001",
            "Rua Atualizada",
            "20",
            "Fundos",
            "Norte",
            "Palmas",
            "TO"
        );

        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(atualizado)
            .when()
                .put("/clientes/me/enderecos/" + id)
            .then()
                .statusCode(204);

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .get("/clientes/me/enderecos/" + id)
            .then()
                .statusCode(200)
                .body("logradouro", equalTo("Rua Atualizada"))
                .body("numero", equalTo("20"));
    }

    @Test
    public void testExcluirEndereco() {
        String token = login("cliente@mouse.com", "123456");
        EnderecoClienteDTO dto = new EnderecoClienteDTO(
            "77004000",
            "Rua Excluir",
            "99",
            null,
            "Centro",
            "Palmas",
            "TO"
        );

        Integer id = given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/clientes/me/enderecos")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .delete("/clientes/me/enderecos/" + id)
            .then()
                .statusCode(204);

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .get("/clientes/me/enderecos/" + id)
            .then()
                .statusCode(404);
    }

    @Test
    public void testIsolamentoEntreClientes() {
        String tokenClienteA = login("cliente@mouse.com", "123456");
        EnderecoClienteDTO dtoA = new EnderecoClienteDTO(
            "77005000",
            "Rua Exclusiva Cliente A",
            "77",
            null,
            "Centro",
            "Palmas",
            "TO"
        );

        Integer idEnderecoA = given()
            .header("Authorization", "Bearer " + tokenClienteA)
            .contentType(ContentType.JSON)
            .body(dtoA)
            .when()
                .post("/clientes/me/enderecos")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
            .contentType(ContentType.JSON)
            .body(new UsuarioSimplesDTO("Cliente B", "cliente.b.endereco@teste.com", "123456"))
            .when()
                .post("/usuarios")
            .then()
                .statusCode(201);

        String tokenClienteB = login("cliente.b.endereco@teste.com", "123456");

        given()
            .header("Authorization", "Bearer " + tokenClienteB)
            .when()
                .get("/clientes/me/enderecos")
            .then()
                .statusCode(200)
                .body("logradouro", not(hasItem("Rua Exclusiva Cliente A")));

        given()
            .header("Authorization", "Bearer " + tokenClienteB)
            .when()
                .get("/clientes/me/enderecos/" + idEnderecoA)
            .then()
                .statusCode(403);

        given()
            .header("Authorization", "Bearer " + tokenClienteB)
            .contentType(ContentType.JSON)
            .body(dtoA)
            .when()
                .put("/clientes/me/enderecos/" + idEnderecoA)
            .then()
                .statusCode(403);

        given()
            .header("Authorization", "Bearer " + tokenClienteB)
            .when()
                .delete("/clientes/me/enderecos/" + idEnderecoA)
            .then()
                .statusCode(403);
    }
}
