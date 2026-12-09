package br.unitins.tp1.resource;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.EnderecoClienteDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.UsuarioCompletoDTO;
import br.unitins.tp1.dto.UsuarioSimplesDTO;
import br.unitins.tp1.dto.UsuarioUpdateDTO;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;

@QuarkusTest
public class UsuarioResourceTest {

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
    public void testCadastrarSimples() {
        UsuarioSimplesDTO dto = new UsuarioSimplesDTO(
            "Maria Silva",
            "maria.simples@teste.com",
            "123456"
        );

        given()
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/usuarios")
            .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("email", equalTo("maria.simples@teste.com"))
                .body("perfil", equalTo("CLIENTE"))
                .body("nome", equalTo("Maria Silva"))
                .body("senha", nullValue())
                .body("senhaHash", nullValue());
    }

    @Test
    public void testCadastrarSimplesEmailDuplicado() {
        UsuarioSimplesDTO dto = new UsuarioSimplesDTO(
            "Duplicado",
            "cliente@mouse.com",
            "123456"
        );

        given()
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/usuarios")
            .then()
                .statusCode(400);
    }

    @Test
    public void testCadastrarSimplesSenhaCurta() {
        UsuarioSimplesDTO dto = new UsuarioSimplesDTO(
            "Curta",
            "curta@teste.com",
            "123"
        );

        given()
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/usuarios")
            .then()
                .statusCode(400);
    }

    @Test
    public void testCadastrarCompleto() {
        EnderecoClienteDTO endereco = new EnderecoClienteDTO(
            "77001000",
            "Quadra 104 Sul",
            "12",
            "Apto 202",
            "Plano Diretor Sul",
            "Palmas",
            "TO"
        );
        UsuarioCompletoDTO dto = new UsuarioCompletoDTO(
            "João Completo",
            "joao.completo@teste.com",
            "123456",
            "11144477735",
            "63988887777",
            LocalDate.of(1995, 3, 20),
            endereco
        );

        given()
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/usuarios/completo")
            .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("email", equalTo("joao.completo@teste.com"))
                .body("perfil", equalTo("CLIENTE"))
                .body("cpf", equalTo("11144477735"));
    }

    @Test
    public void testCadastrarCompletoCpfInvalido() {
        EnderecoClienteDTO endereco = new EnderecoClienteDTO(
            "77001000",
            "Quadra 104 Sul",
            "12",
            null,
            "Plano Diretor Sul",
            "Palmas",
            "TO"
        );
        UsuarioCompletoDTO dto = new UsuarioCompletoDTO(
            "CPF Inválido",
            "cpf.invalido@teste.com",
            "123456",
            "11111111111",
            "63988887777",
            LocalDate.of(1995, 3, 20),
            endereco
        );

        given()
            .contentType(ContentType.JSON)
            .body(dto)
            .when()
                .post("/usuarios/completo")
            .then()
                .statusCode(400);
    }

    @Test
    public void testBuscarPerfilMe() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .get("/usuarios/me")
            .then()
                .statusCode(200)
                .body("email", equalTo("cliente@mouse.com"))
                .body("perfil", equalTo("CLIENTE"))
                .body("nome", equalTo("Cliente Teste"))
                .body("senha", nullValue())
                .body("senhaHash", nullValue());
    }

    @Test
    public void testBuscarPerfilSemToken() {
        given()
            .when()
                .get("/usuarios/me")
            .then()
                .statusCode(401);
    }

    @Test
    public void testBuscarPerfilComAdmin() {
        String tokenAdmin = login("admin@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + tokenAdmin)
            .when()
                .get("/usuarios/me")
            .then()
                .statusCode(403);
    }

    @Test
    public void testAtualizarPerfilMe() {
        UsuarioSimplesDTO cadastro = new UsuarioSimplesDTO(
            "Usuario Edicao",
            "edicao.me@teste.com",
            "123456"
        );

        given()
            .contentType(ContentType.JSON)
            .body(cadastro)
            .when()
                .post("/usuarios")
            .then()
                .statusCode(201);

        String token = login("edicao.me@teste.com", "123456");
        UsuarioUpdateDTO update = new UsuarioUpdateDTO(
            "Usuario Editado",
            "12345678909",
            "63977776666",
            LocalDate.of(1999, 8, 10)
        );

        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(update)
            .when()
                .put("/usuarios/me")
            .then()
                .statusCode(204);

        given()
            .header("Authorization", "Bearer " + token)
            .when()
                .get("/usuarios/me")
            .then()
                .statusCode(200)
                .body("nome", equalTo("Usuario Editado"))
                .body("cpf", equalTo("12345678909"))
                .body("telefone", equalTo("63977776666"));
    }

    @Test
    public void testAlterarSenhaAtualErrada() {
        String token = login("cliente@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new AlterarSenhaDTO("senhaErrada", "nova123"))
            .when()
                .patch("/usuarios/me/senha")
            .then()
                .statusCode(400);
    }

    @Test
    public void testAlterarSenhaSucesso() {
        UsuarioSimplesDTO cadastro = new UsuarioSimplesDTO(
            "Usuario Troca Senha",
            "troca.senha@teste.com",
            "123456"
        );

        given()
            .contentType(ContentType.JSON)
            .body(cadastro)
            .when()
                .post("/usuarios")
            .then()
                .statusCode(201);

        String token = login("troca.senha@teste.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new AlterarSenhaDTO("123456", "novaSenha654"))
            .when()
                .patch("/usuarios/me/senha")
            .then()
                .statusCode(204);

        login("troca.senha@teste.com", "novaSenha654");
    }

    @Test
    public void testAlterarSenhaAdminSucesso() {
        // admin@mouse.com e compartilhado com outras classes de teste:
        // a senha original e restaurada no finally
        String token = login("admin@mouse.com", "123456");

        given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(new AlterarSenhaDTO("123456", "novaSenhaAdmin1"))
            .when()
                .patch("/usuarios/me/senha")
            .then()
                .statusCode(204);

        try {
            login("admin@mouse.com", "novaSenhaAdmin1");
        } finally {
            given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(new AlterarSenhaDTO("novaSenhaAdmin1", "123456"))
                .when()
                    .patch("/usuarios/me/senha")
                .then()
                    .statusCode(204);
        }

        login("admin@mouse.com", "123456");
    }
}
