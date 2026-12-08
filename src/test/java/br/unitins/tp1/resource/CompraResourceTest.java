package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.EnderecoClienteDTO;
import br.unitins.tp1.dto.ItemCompraDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.UsuarioSimplesDTO;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

// Os testes compram apenas o PS-100 (id 2) e o M650 (id 3), cujos estoques não são
// verificados por outras classes de teste. O endereço 1 pertence ao Cliente Teste (import.sql).
@QuarkusTest
public class CompraResourceTest {

    private static final long MOUSE_PS100 = 2L;   // preço 349.90
    private static final long MOUSE_M650 = 3L;    // preço 199.90
    private static final long ENDERECO_CLIENTE_TESTE = 1L;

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

    private String cadastrarCliente(String email) {
        given()
            .contentType(ContentType.JSON)
            .body(new UsuarioSimplesDTO("Cliente Compra", email, "123456"))
            .when()
                .post("/usuarios")
            .then()
                .statusCode(201);
        return login(email, "123456");
    }

    private Integer cadastrarEndereco(String token) {
        EnderecoClienteDTO dto = new EnderecoClienteDTO(
            "77010000", "Rua das Compras", "1", null, "Centro", "Palmas", "TO");
        return given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/clientes/me/enderecos")
            .then()
                .statusCode(201)
                .extract()
                .path("id");
    }

    private Integer estoque(long mouseId) {
        return given()
            .when()
                .get("/produtos/" + mouseId)
            .then()
                .statusCode(200)
                .extract()
                .path("estoque");
    }

    private Integer comprar(String token, long enderecoId, long mouseId, int quantidade) {
        return given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new CompraDTO(enderecoId, List.of(new ItemCompraDTO(mouseId, quantidade))))
            .when()
                .post("/compras")
            .then()
                .statusCode(201)
                .extract()
                .path("id");
    }

    @Test
    public void testCriarCompra() {
        String token = login("cliente@mouse.com", "123456");
        Integer estoqueM650Antes = estoque(MOUSE_M650);
        Integer estoquePs100Antes = estoque(MOUSE_PS100);

        // Preço e total enviados pelo cliente devem ser ignorados: o servidor calcula
        Map<String, Object> corpo = Map.of(
            "enderecoId", ENDERECO_CLIENTE_TESTE,
            "total", 1.00,
            "itens", List.of(
                Map.of("mouseId", MOUSE_M650, "quantidade", 2, "precoUnitario", 0.01),
                Map.of("mouseId", MOUSE_PS100, "quantidade", 1, "precoUnitario", 0.01)
            )
        );

        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(corpo)
            .when()
                .post("/compras")
            .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("data", notNullValue())
                .body("status", equalTo("PENDENTE"))
                .body("total", equalTo(749.70f))
                .body("itens", hasSize(2))
                .body("itens.find { it.mouseId == 3 }.precoUnitario", equalTo(199.90f))
                .body("itens.find { it.mouseId == 3 }.subtotal", equalTo(399.80f))
                .body("itens.find { it.mouseId == 2 }.precoUnitario", equalTo(349.90f))
                .body("enderecoEntrega.logradouro", equalTo("Quadra 104 Sul"));

        assertEquals(estoqueM650Antes - 2, estoque(MOUSE_M650));
        assertEquals(estoquePs100Antes - 1, estoque(MOUSE_PS100));
    }

    @Test
    public void testCriarCompraEstoqueInsuficiente() {
        String token = login("cliente@mouse.com", "123456");
        Integer estoquePs100Antes = estoque(MOUSE_PS100);

        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new CompraDTO(ENDERECO_CLIENTE_TESTE, List.of(new ItemCompraDTO(MOUSE_PS100, 9999))))
            .when()
                .post("/compras")
            .then()
                .statusCode(400);

        assertEquals(estoquePs100Antes, estoque(MOUSE_PS100));
    }

    @Test
    public void testCriarCompraFalhaNoSegundoItemNaoGravaNada() {
        String token = cadastrarCliente("cliente.compra.rollback@teste.com");
        Integer enderecoId = cadastrarEndereco(token);
        Integer estoqueM650Antes = estoque(MOUSE_M650);
        Integer estoquePs100Antes = estoque(MOUSE_PS100);

        // O M650 (id 3) é processado depois do PS-100 (id 2) por causa da ordenação;
        // o PS-100 tem estoque, o M650 não tem 9999 unidades
        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new CompraDTO(enderecoId.longValue(), List.of(
                new ItemCompraDTO(MOUSE_PS100, 1),
                new ItemCompraDTO(MOUSE_M650, 9999))))
            .when()
                .post("/compras")
            .then()
                .statusCode(400);

        assertEquals(estoqueM650Antes, estoque(MOUSE_M650));
        assertEquals(estoquePs100Antes, estoque(MOUSE_PS100));

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .get("/compras")
            .then()
                .statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    public void testCriarCompraComEnderecoDeOutroCliente() {
        String tokenOutro = cadastrarCliente("cliente.compra.endereco@teste.com");
        Integer estoqueM650Antes = estoque(MOUSE_M650);

        given()
            .header("Authorization", "Bearer " + tokenOutro)
            .contentType(ContentType.JSON)
            .body(new CompraDTO(ENDERECO_CLIENTE_TESTE, List.of(new ItemCompraDTO(MOUSE_M650, 1))))
            .when()
                .post("/compras")
            .then()
                .statusCode(404);

        assertEquals(estoqueM650Antes, estoque(MOUSE_M650));

        given()
            .header("Authorization", "Bearer " + tokenOutro)
            .when()
                .get("/compras")
            .then()
                .statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    public void testCriarCompraComEnderecoInexistente() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new CompraDTO(99999L, List.of(new ItemCompraDTO(MOUSE_M650, 1))))
            .when()
                .post("/compras")
            .then()
                .statusCode(404);
    }

    @Test
    public void testCriarCompraComProdutoInexistente() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new CompraDTO(ENDERECO_CLIENTE_TESTE, List.of(new ItemCompraDTO(99999L, 1))))
            .when()
                .post("/compras")
            .then()
                .statusCode(404);
    }

    @Test
    public void testCriarCompraInvalida() {
        String token = login("cliente@mouse.com", "123456");

        // sem itens
        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new CompraDTO(ENDERECO_CLIENTE_TESTE, List.of()))
            .when()
                .post("/compras")
            .then()
                .statusCode(400);

        // quantidade zero
        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new CompraDTO(ENDERECO_CLIENTE_TESTE, List.of(new ItemCompraDTO(MOUSE_M650, 0))))
            .when()
                .post("/compras")
            .then()
                .statusCode(400);

        // sem endereço
        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new CompraDTO(null, List.of(new ItemCompraDTO(MOUSE_M650, 1))))
            .when()
                .post("/compras")
            .then()
                .statusCode(400);

        // produto repetido
        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new CompraDTO(ENDERECO_CLIENTE_TESTE, List.of(
                new ItemCompraDTO(MOUSE_M650, 1),
                new ItemCompraDTO(MOUSE_M650, 1))))
            .when()
                .post("/compras")
            .then()
                .statusCode(400);
    }

    @Test
    public void testHistoricoSomenteDoProprioUsuario() {
        String tokenA = cadastrarCliente("cliente.compra.a@teste.com");
        Integer enderecoA = cadastrarEndereco(tokenA);
        Integer primeiraCompra = comprar(tokenA, enderecoA, MOUSE_M650, 1);
        Integer segundaCompra = comprar(tokenA, enderecoA, MOUSE_PS100, 1);

        // A vê as próprias compras, mais recentes primeiro
        given()
            .header("Authorization", "Bearer " + tokenA)
            .when()
                .get("/compras")
            .then()
                .statusCode(200)
                .body("$", hasSize(2))
                .body("[0].id", equalTo(segundaCompra))
                .body("[1].id", equalTo(primeiraCompra))
                .body("[0].quantidadeItens", equalTo(1))
                .body("[0].total", equalTo(349.90f));

        String tokenB = cadastrarCliente("cliente.compra.b@teste.com");
        Integer enderecoB = cadastrarEndereco(tokenB);
        Integer compraB = comprar(tokenB, enderecoB, MOUSE_M650, 1);

        // B vê somente a própria compra
        given()
            .header("Authorization", "Bearer " + tokenB)
            .when()
                .get("/compras")
            .then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("id", hasItem(compraB))
                .body("id", not(hasItem(primeiraCompra)))
                .body("id", not(hasItem(segundaCompra)));

        // B não acessa a compra de A pelo id
        given()
            .header("Authorization", "Bearer " + tokenB)
            .when()
                .get("/compras/" + primeiraCompra)
            .then()
                .statusCode(404);
    }

    @Test
    public void testBuscarCompraPorId() {
        String token = login("cliente@mouse.com", "123456");
        Integer id = comprar(token, ENDERECO_CLIENTE_TESTE, MOUSE_M650, 1);

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .get("/compras/" + id)
            .then()
                .statusCode(200)
                .body("id", equalTo(id))
                .body("total", equalTo(199.90f))
                .body("itens", hasSize(1))
                .body("itens[0].mouseId", equalTo((int) MOUSE_M650))
                .body("itens[0].modelo", equalTo("M650"))
                .body("itens[0].quantidade", equalTo(1))
                .body("itens[0].precoUnitario", equalTo(199.90f))
                .body("enderecoEntrega.cidade", equalTo("Palmas"));
    }

    @Test
    public void testBuscarCompraInexistente() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .get("/compras/99999")
            .then()
                .statusCode(404);
    }

    @Test
    public void testComprasSemToken() {
        given()
            .contentType(ContentType.JSON)
            .body(new CompraDTO(ENDERECO_CLIENTE_TESTE, List.of(new ItemCompraDTO(MOUSE_M650, 1))))
            .when()
                .post("/compras")
            .then()
                .statusCode(401);

        given().when().get("/compras").then().statusCode(401);
        given().when().get("/compras/1").then().statusCode(401);
    }

    @Test
    public void testComprasComAdmin() {
        String tokenAdmin = login("admin@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + tokenAdmin)
            .contentType(ContentType.JSON)
            .body(new CompraDTO(ENDERECO_CLIENTE_TESTE, List.of(new ItemCompraDTO(MOUSE_M650, 1))))
            .when()
                .post("/compras")
            .then()
                .statusCode(403);

        given().header("Authorization", "Bearer " + tokenAdmin).when().get("/compras").then().statusCode(403);
        given().header("Authorization", "Bearer " + tokenAdmin).when().get("/compras/1").then().statusCode(403);
    }
}
