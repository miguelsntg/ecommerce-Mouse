package br.unitins.tp1.resource;

import java.util.function.Supplier;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.logging.Logger;

import br.unitins.tp1.dto.MouseResumoDTO;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.Mouse;
import br.unitins.tp1.service.ListaDesejoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/lista-desejos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class ListaDesejoResource {

    private static final Logger LOG = Logger.getLogger(ListaDesejoResource.class);

    @Inject
    ListaDesejoService service;

    @Inject
    JsonWebToken jwt;

    @GET
    public Response listar() {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Listando lista de desejos: usuarioId=%d", usuarioId);
        return executar("listar lista de desejos", usuarioId, null, () -> Response.ok(
                service.listar(usuarioId).stream()
                        .map(MouseResumoDTO::fromEntity)
                        .toList())
                .build());
    }

    @POST
    @Path("/{mouseId}")
    public Response adicionar(@PathParam("mouseId") Long mouseId) {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Adicionando produto à lista de desejos: usuarioId=%d, mouseId=%d", usuarioId, mouseId);
        return executar("adicionar produto à lista de desejos", usuarioId, mouseId, () -> {
            Mouse mouse = service.adicionar(usuarioId, mouseId);
            LOG.infof("Produto adicionado à lista de desejos: usuarioId=%d, mouseId=%d", usuarioId, mouseId);
            return Response.status(Response.Status.CREATED)
                    .entity(MouseResumoDTO.fromEntity(mouse))
                    .build();
        });
    }

    @DELETE
    @Path("/{mouseId}")
    public Response remover(@PathParam("mouseId") Long mouseId) {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Removendo produto da lista de desejos: usuarioId=%d, mouseId=%d", usuarioId, mouseId);
        return executar("remover produto da lista de desejos", usuarioId, mouseId, () -> {
            service.remover(usuarioId, mouseId);
            LOG.infof("Produto removido da lista de desejos: usuarioId=%d, mouseId=%d", usuarioId, mouseId);
            return Response.noContent().build();
        });
    }

    private Long getUsuarioIdLogado() {
        return Long.valueOf(jwt.getSubject());
    }

    private Response executar(String operacao, Long usuarioId, Long mouseId, Supplier<Response> acao) {
        try {
            return acao.get();
        } catch (ValidationException e) {
            LOG.warnf("Produto duplicado na lista de desejos: usuarioId=%d, mouseId=%d", usuarioId, mouseId);
            throw e;
        } catch (EntityNotFoundException e) {
            LOG.warnf("Falha ao %s (%s): usuarioId=%d, mouseId=%d", operacao, e.getMessage(), usuarioId, mouseId);
            throw e;
        } catch (Exception e) {
            LOG.errorf(e, "Erro inesperado ao %s: usuarioId=%d", operacao, usuarioId);
            throw e;
        }
    }
}
