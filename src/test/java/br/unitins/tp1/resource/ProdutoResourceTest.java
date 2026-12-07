package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

// Os testes não dependem do total exato de mouses, porque outros testes (MouseResourceTest)
// cadastram mouses na mesma execução. Por isso usam hasItem/everyItem.
@QuarkusTest
public class ProdutoResourceTest {

    private Integer idPorModelo(String modelo) {
        return given()
            .queryParam("nome", modelo)
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .extract()
                .path("itens.find { it.modelo == '" + modelo + "' }.id");
    }

    // ---------- GET /produtos ----------

    @Test
    public void testBuscarSemFiltrosSemToken() {
        given()
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("page", equalTo(0))
                .body("size", equalTo(10))
                .body("totalItens", greaterThanOrEqualTo(6))
                .body("totalPaginas", greaterThanOrEqualTo(1))
                .body("itens.modelo", hasItems("G203", "G Pro X Superlight 2", "M806 Vertical"))
                // resumo não expõe dados administrativos nem detalhes técnicos
                .body("itens[0]", not(hasKey("fornecedorId")))
                .body("itens[0]", not(hasKey("estoque")))
                .body("itens[0]", not(hasKey("sensor")));
    }

    @Test
    public void testResumoCamposEDisponibilidade() {
        given()
            .queryParam("nome", "M806")
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("itens", hasSize(1))
                .body("itens[0].marca", equalTo("Redragon"))
                .body("itens[0].modelo", equalTo("M806 Vertical"))
                .body("itens[0].tipo", equalTo("ERGONOMICO"))
                .body("itens[0].preco", equalTo(179.90f))
                .body("itens[0].disponivel", equalTo(false));
    }

    @Test
    public void testFiltroNome() {
        given()
            .queryParam("nome", "superlight")
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("itens.modelo", hasItem("G Pro X Superlight 2"))
                .body("itens.modelo", everyItem(containsStringIgnoringCase("superlight")));
    }

    @Test
    public void testFiltroMarca() {
        given()
            .queryParam("marca", "redragon")
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("itens.modelo", hasItems("M650", "M806 Vertical"))
                .body("itens.marca", everyItem(equalTo("Redragon")));
    }

    @Test
    public void testFiltroTipoGamer() {
        given()
            .queryParam("tipo", "GAMER")
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("itens.modelo", hasItem("G Pro X Superlight 2"))
                .body("itens.modelo", not(hasItem("G203")))
                .body("itens.tipo", everyItem(equalTo("GAMER")));
    }

    @Test
    public void testFiltroTipoErgonomicoMinusculo() {
        given()
            .queryParam("tipo", "ergonomico")
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("itens.modelo", hasItem("M806 Vertical"))
                .body("itens.tipo", everyItem(equalTo("ERGONOMICO")));
    }

    @Test
    public void testFiltroTipoInvalido() {
        given()
            .queryParam("tipo", "SEM_FIO")
            .when()
                .get("/produtos")
            .then()
                .statusCode(400);
    }

    @Test
    public void testFiltroPrecoMin() {
        given()
            .queryParam("precoMin", "300")
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("itens.modelo", hasItems("PS-100", "G Pro X Superlight 2"))
                .body("itens.modelo", not(hasItem("G203")))
                .body("itens.preco", everyItem(greaterThanOrEqualTo(300f)));
    }

    @Test
    public void testFiltroPrecoMax() {
        given()
            .queryParam("precoMax", "180")
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("itens.modelo", hasItems("G203", "M806 Vertical"))
                .body("itens.modelo", not(hasItem("PS-100")))
                .body("itens.preco", everyItem(lessThanOrEqualTo(180f)));
    }

    @Test
    public void testFiltroFaixaDePreco() {
        given()
            .queryParam("precoMin", "190")
            .queryParam("precoMax", "230")
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("itens.modelo", hasItems("M650", "X6"))
                .body("itens.preco", everyItem(allOf(greaterThanOrEqualTo(190f), lessThanOrEqualTo(230f))));
    }

    @Test
    public void testFiltrosCombinados() {
        given()
            .queryParam("marca", "Logitech")
            .queryParam("tipo", "PADRAO")
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("itens.modelo", hasItem("G203"))
                .body("itens.modelo", not(hasItem("G Pro X Superlight 2")));
    }

    @Test
    public void testPrecoMinMaiorQuePrecoMax() {
        given()
            .queryParam("precoMin", "500")
            .queryParam("precoMax", "100")
            .when()
                .get("/produtos")
            .then()
                .statusCode(400);
    }

    @Test
    public void testPrecoInvalido() {
        given()
            .queryParam("precoMin", "abc")
            .when()
                .get("/produtos")
            .then()
                .statusCode(400);
    }

    @Test
    public void testPrecoNegativo() {
        given()
            .queryParam("precoMax", "-1")
            .when()
                .get("/produtos")
            .then()
                .statusCode(400);
    }

    @Test
    public void testPaginacao() {
        List<String> pagina0 = given()
            .queryParam("page", 0)
            .queryParam("size", 2)
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("page", equalTo(0))
                .body("size", equalTo(2))
                .body("itens", hasSize(2))
                .body("totalPaginas", greaterThanOrEqualTo(3))
                .extract()
                .path("itens.modelo");

        List<String> pagina1 = given()
            .queryParam("page", 1)
            .queryParam("size", 2)
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("page", equalTo(1))
                .body("itens", hasSize(2))
                .extract()
                .path("itens.modelo");

        assertTrue(Collections.disjoint(pagina0, pagina1), "Páginas diferentes não podem repetir produtos");
    }

    @Test
    public void testPaginaAlemDoFimRetornaVazia() {
        given()
            .queryParam("page", 1000)
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("itens", hasSize(0));
    }

    @Test
    public void testPaginacaoInvalida() {
        given().queryParam("size", 0).when().get("/produtos").then().statusCode(400);
        given().queryParam("size", 101).when().get("/produtos").then().statusCode(400);
        given().queryParam("page", -1).when().get("/produtos").then().statusCode(400);
    }

    // ---------- GET /produtos/{id} ----------

    @Test
    public void testDetalheMouseGamer() {
        Integer id = idPorModelo("G Pro X Superlight 2");

        given()
            .when()
                .get("/produtos/" + id)
            .then()
                .statusCode(200)
                .body("id", equalTo(id))
                .body("marca", equalTo("Logitech"))
                .body("tipo", equalTo("GAMER"))
                .body("preco", equalTo(899.90f))
                .body("disponivel", equalTo(true))
                .body("estoque", equalTo(12))
                .body("sensor", equalTo("HERO 25K"))
                .body("tipoSwitch", equalTo("OPTICAL"))
                .body("dpiMaximo", equalTo(32000))
                .body("taxaPollingHz", equalTo(2000))
                .body("baseCarregamento.modelo", equalTo("Powerplay 2"))
                .body("$", not(hasKey("vertical")))
                .body("$", not(hasKey("fornecedorId")));
    }

    @Test
    public void testDetalheMouseErgonomico() {
        Integer id = idPorModelo("M806 Vertical");

        given()
            .when()
                .get("/produtos/" + id)
            .then()
                .statusCode(200)
                .body("tipo", equalTo("ERGONOMICO"))
                .body("vertical", equalTo(true))
                .body("disponivel", equalTo(false))
                .body("estoque", equalTo(0))
                .body("$", not(hasKey("dpiMaximo")))
                .body("$", not(hasKey("taxaPollingHz")))
                .body("$", not(hasKey("baseCarregamento")));
    }

    @Test
    public void testDetalheMousePadrao() {
        given()
            .when()
                .get("/produtos/1")
            .then()
                .statusCode(200)
                .body("modelo", equalTo("G203"))
                .body("tipo", equalTo("PADRAO"))
                .body("sensor", equalTo("HERO 25K"))
                .body("$", not(hasKey("dpiMaximo")))
                .body("$", not(hasKey("vertical")));
    }

    @Test
    public void testDetalheProdutoInexistente() {
        given()
            .when()
                .get("/produtos/99999")
            .then()
                .statusCode(404);
    }
}
