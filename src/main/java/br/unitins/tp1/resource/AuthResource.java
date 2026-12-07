package br.unitins.tp1.resource;

import java.util.function.Supplier;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.TokenResponseDTO;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.TokenJwtService;
import br.unitins.tp1.service.UsuarioService;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private static final Logger LOG = Logger.getLogger(AuthResource.class);

    @Inject
    UsuarioService usuarioService;

    @Inject
    TokenJwtService tokenJwtService;

    @POST
    @Path("/login")
    @PermitAll
    public Response login(@Valid LoginDTO dto) {
        LOG.debug("Tentativa de login");
        return executar("realizar login", () -> {
            Usuario usuario = usuarioService.autenticar(dto.email(), dto.senha());
            if (usuario == null) {
                LOG.warnf("Falha de login");
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }

            String token = tokenJwtService.gerarToken(usuario);
            LOG.infof("Login realizado: usuarioId=%d", usuario.getId());
            return Response.ok(new TokenResponseDTO(token)).build();
        });
    }

    private Response executar(String operacao, Supplier<Response> acao) {
        try {
            return acao.get();
        } catch (ValidationException | EntityNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOG.errorf(e, "Erro inesperado ao %s", operacao);
            throw e;
        }
    }
}
