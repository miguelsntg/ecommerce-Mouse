package br.unitins.tp1.resource;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.EnderecoClienteDTO;
import br.unitins.tp1.dto.ItemCompraDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.MouseDTO;
import br.unitins.tp1.dto.UsuarioSimplesDTO;
import br.unitins.tp1.model.Switch;
import br.unitins.tp1.model.TipoMouse;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.notNullValue;

@QuarkusTest
public class MouseResourceTest {

    private String obterTokenAdmin() {
        return given()
            .contentType(ContentType.JSON)
            .body(new LoginDTO("admin@mouse.com", "123456"))
            .when()
                .post("/auth/login")
            .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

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
            .header("Authorization", "Bearer " + obterTokenAdmin())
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
            .header("Authorization", "Bearer " + obterTokenAdmin())
            .contentType(ContentType.JSON)
            .body(dtoInvalido)
            .when()
                .post("/mouses")
            .then()
                .statusCode(400);
    }

    @Test
    public void testAtualizar() {
        String token = obterTokenAdmin();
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
            .header("Authorization", "Bearer " + token)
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
            .header("Authorization", "Bearer " + token)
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
            .header("Authorization", "Bearer " + obterTokenAdmin())
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .put("/mouses/99999")
            .then()
                .statusCode(404);
    }

    @Test
    public void testExcluir() {
        String token = obterTokenAdmin();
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
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/mouses")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
            .header("Authorization", "Bearer " + token)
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

    @Test
    public void testExcluirInexistente() {
        given()
            .header("Authorization", "Bearer " + obterTokenAdmin())
            .when()
                .delete("/mouses/999999")
            .then()
                .statusCode(404);
    }

    // ---------- Exclusão lógica ----------

    private Integer criarMousePadrao(String token, String modelo) {
        MouseDTO dto = new MouseDTO(1L, modelo, new BigDecimal("150.00"), 5, 1L, 1L,
            Switch.OPTICAL, null, TipoMouse.PADRAO, null, null, null);
        return given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/mouses")
            .then()
                .statusCode(201)
                .extract()
                .path("id");
    }

    private String cadastrarCliente(String email) {
        given()
            .contentType(ContentType.JSON)
            .body(new UsuarioSimplesDTO("Cliente Exclusao", email, "123456"))
            .when()
                .post("/usuarios")
            .then()
                .statusCode(201);
        return given()
            .contentType(ContentType.JSON)
            .body(new LoginDTO(email, "123456"))
            .when()
                .post("/auth/login")
            .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    private Integer cadastrarEndereco(String tokenCliente) {
        return given()
            .header("Authorization", "Bearer " + tokenCliente)
            .contentType(ContentType.JSON)
            .body(new EnderecoClienteDTO("77010000", "Rua Exclusao", "1", null, "Centro", "Palmas", "TO"))
            .when()
                .post("/clientes/me/enderecos")
            .then()
                .statusCode(201)
                .extract()
                .path("id");
    }

    private CompraDTO compraDe(Integer enderecoId, Integer mouseId) {
        return new CompraDTO(enderecoId.longValue(),
            List.of(new ItemCompraDTO(mouseId.longValue(), 1)));
    }

    @Test
    public void testExcluirMouseCompradoPreservaHistorico() {
        String tokenAdmin = obterTokenAdmin();
        String tokenCliente = cadastrarCliente("exclusao.compra@teste.com");
        Integer enderecoId = cadastrarEndereco(tokenCliente);
        Integer mouseId = criarMousePadrao(tokenAdmin, "Excluido Vendido");

        Integer compraId = given()
            .header("Authorization", "Bearer " + tokenCliente)
            .contentType(ContentType.JSON)
            .body(compraDe(enderecoId, mouseId))
            .when()
                .post("/compras")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Antes da exclusão lógica, isto dava 500 (chave estrangeira de ItemCompra)
        given()
            .header("Authorization", "Bearer " + tokenAdmin)
            .when()
                .delete("/mouses/" + mouseId)
            .then()
                .statusCode(204);

        // O histórico do cliente continua mostrando o item
        given()
            .header("Authorization", "Bearer " + tokenCliente)
            .when()
                .get("/compras/" + compraId)
            .then()
                .statusCode(200)
                .body("itens[0].mouseId", equalTo(mouseId))
                .body("itens[0].modelo", equalTo("Excluido Vendido"));

        // O mouse sai do CRUD e da vitrine
        given().when().get("/mouses/" + mouseId).then().statusCode(404);
        given().when().get("/produtos/" + mouseId).then().statusCode(404);
        given()
            .queryParam("nome", "Excluido Vendido")
            .when()
                .get("/produtos")
            .then()
                .statusCode(200)
                .body("totalItens", equalTo(0));

        // Não pode ser comprado de novo nem excluído duas vezes
        given()
            .header("Authorization", "Bearer " + tokenCliente)
            .contentType(ContentType.JSON)
            .body(compraDe(enderecoId, mouseId))
            .when()
                .post("/compras")
            .then()
                .statusCode(404);
        given()
            .header("Authorization", "Bearer " + tokenAdmin)
            .when()
                .delete("/mouses/" + mouseId)
            .then()
                .statusCode(404);
    }

    @Test
    public void testExcluirMouseRemoveDaListaDeDesejos() {
        String tokenAdmin = obterTokenAdmin();
        String tokenCliente = cadastrarCliente("exclusao.lista@teste.com");
        Integer mouseId = criarMousePadrao(tokenAdmin, "Excluido Desejado");

        given()
            .header("Authorization", "Bearer " + tokenCliente)
            .when()
                .post("/lista-desejos/" + mouseId)
            .then()
                .statusCode(201);

        // Antes da exclusão lógica, isto dava 500 (chave estrangeira de lista_desejo_mouse)
        given()
            .header("Authorization", "Bearer " + tokenAdmin)
            .when()
                .delete("/mouses/" + mouseId)
            .then()
                .statusCode(204);

        given()
            .header("Authorization", "Bearer " + tokenCliente)
            .when()
                .get("/lista-desejos")
            .then()
                .statusCode(200)
                .body("id", not(hasItem(mouseId)));

        given()
            .header("Authorization", "Bearer " + tokenCliente)
            .when()
                .post("/lista-desejos/" + mouseId)
            .then()
                .statusCode(404);
    }
}

