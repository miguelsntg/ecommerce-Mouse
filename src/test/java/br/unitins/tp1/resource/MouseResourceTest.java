package br.unitins.tp1.resource;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.MouseDTO;
import br.unitins.tp1.model.Switch;
import br.unitins.tp1.model.TipoMouse;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.notNullValue;

@QuarkusTest
public class MouseResourceTest {

    @Test
    public void testListar() {
        given()
            .when()
                .get("/mouses")
            .then()
                .statusCode(200)
                .body("$", notNullValue())
                .body("modelo", hasItem("G203"));
    }

    @Test
    public void testBuscarPorId() {
        given()
            .when()
                .get("/mouses/1")
            .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("modelo", equalTo("G203"))
                .body("preco", equalTo(149.90f))
                .body("estoque", equalTo(25));
    }

    @Test
    public void testBuscarPorIdInexistente() {
        given()
            .when()
                .get("/mouses/99999")
            .then()
                .statusCode(404);
    }

    @Test
    public void testBuscarPorMarca() {
        given()
            .when()
                .get("/mouses/marca/Logitech")
            .then()
                .statusCode(200)
                .body("modelo", hasItem("G203"));
    }

    @Test
    public void testBuscarPorModelo() {
        given()
            .when()
                .get("/mouses/modelo/G203")
            .then()
                .statusCode(200)
                .body("modelo", hasItem("G203"));
    }

    @Test
    public void testInserir() {
        MouseDTO dto = new MouseDTO(
            1L,
            "G Pro X",
            new BigDecimal("599.90"),
            12,
            1L,
            1L,
            Switch.OPTICAL,
            null,
            TipoMouse.PADRAO,
            null,
            null,
            null
        );

        given()
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/mouses")
            .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("modelo", equalTo("G Pro X"))
                .body("preco", equalTo(599.90f))
                .body("estoque", equalTo(12));
    }

    @Test
    public void testInserirValidacaoInvalida() {
        MouseDTO dtoInvalido = new MouseDTO(
            null,
            "",
            BigDecimal.ZERO,
            -1,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );

        given()
            .contentType(ContentType.JSON)
            .body(dtoInvalido)
            .when()
                .post("/mouses")
            .then()
                .statusCode(400);
    }

    @Test
    public void testAtualizar() {
        MouseDTO dtoInicial = new MouseDTO(
            1L,
            "Mouse Temp",
            new BigDecimal("250.00"),
            5,
            1L,
            1L,
            Switch.OPTICAL,
            null,
            TipoMouse.PADRAO,
            null,
            null,
            null
        );

        Integer id = given()
            .contentType(ContentType.JSON)
            .body(dtoInicial)
            .when()
                .post("/mouses")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        MouseDTO dtoAtualizado = new MouseDTO(
            1L,
            "Mouse Atualizado",
            new BigDecimal("299.90"),
            0,
            1L,
            1L,
            Switch.OPTICAL,
            null,
            TipoMouse.PADRAO,
            null,
            null,
            null
        );

        given()
            .contentType(ContentType.JSON)
            .body(dtoAtualizado)
            .when()
                .put("/mouses/" + id)
            .then()
                .statusCode(204);

        given()
            .when()
                .get("/mouses/" + id)
            .then()
                .statusCode(200)
                .body("modelo", equalTo("Mouse Atualizado"))
                .body("preco", equalTo(299.90f))
                .body("estoque", equalTo(0));
    }

    @Test
    public void testAtualizarInexistente() {
        MouseDTO dto = new MouseDTO(
            1L,
            "Inexistente",
            new BigDecimal("100.00"),
            1,
            1L,
            1L,
            Switch.OPTICAL,
            null,
            TipoMouse.PADRAO,
            null,
            null,
            null
        );

        given()
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .put("/mouses/99999")
            .then()
                .statusCode(404);
    }

    @Test
    public void testExcluir() {
        MouseDTO dto = new MouseDTO(
            1L,
            "Mouse Excluir",
            new BigDecimal("180.00"),
            3,
            1L,
            1L,
            Switch.OPTICAL,
            null,
            TipoMouse.PADRAO,
            null,
            null,
            null
        );

        Integer id = given()
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/mouses")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
            .when()
                .delete("/mouses/" + id)
            .then()
                .statusCode(204);

        given()
            .when()
                .get("/mouses/" + id)
            .then()
                .statusCode(404);
    }
}

