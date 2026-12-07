package br.unitins.tp1.resource;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.MarcaDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.dto.UsuarioSimplesDTO;
import br.unitins.tp1.model.TokenRecuperacaoSenha;
import br.unitins.tp1.repository.TokenRecuperacaoSenhaRepository;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.MockMailbox;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@QuarkusTest
public class AuthResourceTest {

    @Inject
    MockMailbox mailbox;

    @Inject
    TokenRecuperacaoSenhaRepository tokenRepository;

    @BeforeEach
    void limparMailbox() {
        mailbox.clear();
    }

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

    @Test
    public void testEsqueciSenhaEmailInexistente() {
        given()
            .contentType(ContentType.JSON)
            .body(new EsqueciSenhaDTO("nao.existe@teste.com"))
            .when()
                .post("/auth/esqueci-senha")
            .then()
                .statusCode(202);

        assertEquals(0, mailbox.getTotalMessagesSent());
    }

    @Test
    public void testFluxoCompletoRecuperacaoSenha() {
        String email = "recuperacao.fluxo@teste.com";
        cadastrarUsuario(email);

        given()
            .contentType(ContentType.JSON)
            .body(new EsqueciSenhaDTO(email))
            .when()
                .post("/auth/esqueci-senha")
            .then()
                .statusCode(202);

        String token = extrairTokenDoEmail(email);

        given()
            .contentType(ContentType.JSON)
            .body(new RedefinirSenhaDTO(token, "novaSenha789"))
            .when()
                .post("/auth/redefinir-senha")
            .then()
                .statusCode(204);

        login(email, "novaSenha789");
    }

    @Test
    public void testTokenRecuperacaoReutilizado() {
        String email = "recuperacao.reuso@teste.com";
        cadastrarUsuario(email);

        given()
            .contentType(ContentType.JSON)
            .body(new EsqueciSenhaDTO(email))
            .when()
                .post("/auth/esqueci-senha")
            .then()
                .statusCode(202);

        String token = extrairTokenDoEmail(email);

        given()
            .contentType(ContentType.JSON)
            .body(new RedefinirSenhaDTO(token, "novaSenha123"))
            .when()
                .post("/auth/redefinir-senha")
            .then()
                .statusCode(204);

        given()
            .contentType(ContentType.JSON)
            .body(new RedefinirSenhaDTO(token, "outraSenha456"))
            .when()
                .post("/auth/redefinir-senha")
            .then()
                .statusCode(400);
    }

    @Test
    public void testTokenRecuperacaoExpirado() {
        String email = "recuperacao.expirado@teste.com";
        cadastrarUsuario(email);

        given()
            .contentType(ContentType.JSON)
            .body(new EsqueciSenhaDTO(email))
            .when()
                .post("/auth/esqueci-senha")
            .then()
                .statusCode(202);

        String token = extrairTokenDoEmail(email);
        expirarToken(token);

        given()
            .contentType(ContentType.JSON)
            .body(new RedefinirSenhaDTO(token, "novaSenha123"))
            .when()
                .post("/auth/redefinir-senha")
            .then()
                .statusCode(400);
    }

    private void cadastrarUsuario(String email) {
        given()
            .contentType(ContentType.JSON)
            .body(new UsuarioSimplesDTO("Usuario Recuperacao", email, "123456"))
            .when()
                .post("/usuarios")
            .then()
                .statusCode(201);
    }

    private String extrairTokenDoEmail(String email) {
        List<Mail> sent = mailbox.getMailsSentTo(email);
        assertFalse(sent.isEmpty());
        String[] linhas = sent.get(0).getText().split("\\R");
        for (int i = 0; i < linhas.length - 1; i++) {
            if (linhas[i].startsWith("Token de recuperação")) {
                return linhas[i + 1].trim();
            }
        }
        throw new IllegalStateException("Token não encontrado no e-mail");
    }

    @Transactional
    void expirarToken(String token) {
        TokenRecuperacaoSenha registro = tokenRepository.findByToken(token);
        registro.setExpiracao(LocalDateTime.now().minusMinutes(5));
    }
}
