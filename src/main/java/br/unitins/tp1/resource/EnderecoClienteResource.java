package br.unitins.tp1.resource;

import java.util.function.Supplier;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.logging.Logger;

import br.unitins.tp1.dto.EnderecoClienteDTO;
import br.unitins.tp1.dto.EnderecoClienteResponseDTO;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.EnderecoCliente;
import br.unitins.tp1.service.EnderecoClienteService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/clientes/me/enderecos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class EnderecoClienteResource {

    private static final Logger LOG = Logger.getLogger(EnderecoClienteResource.class);

    @Inject
    EnderecoClienteService service;

    @Inject
    JsonWebToken jwt;

    @GET
    public Response listar() {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Listando endereços do cliente: usuarioId=%d", usuarioId);
        return executar("listar endereços", () -> Response.ok(
                service.listarPorUsuario(usuarioId).stream()
                        .map(EnderecoClienteResponseDTO::fromEntity)
                        .toList())
                .build());
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Buscando endereço: enderecoId=%d, usuarioId=%d", id, usuarioId);
        return executar("buscar endereço", () -> {
            Response erroAcesso = validarPropriedade(id, usuarioId);
            if (erroAcesso != null) {
                return erroAcesso;
            }
            EnderecoCliente endereco = service.buscarPorId(id);
            return Response.ok(EnderecoClienteResponseDTO.fromEntity(endereco)).build();
        });
    }

    @POST
    public Response inserir(@Valid EnderecoClienteDTO dto) {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Criando endereço: usuarioId=%d", usuarioId);
        return executar("criar endereço", () -> {
            EnderecoCliente criado = service.criar(usuarioId, dto);
            LOG.infof("Endereço criado: enderecoId=%d, usuarioId=%d", criado.getId(), usuarioId);
            return Response.status(Response.Status.CREATED)
                    .entity(EnderecoClienteResponseDTO.fromEntity(criado))
                    .build();
        });
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid EnderecoClienteDTO dto) {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Atualizando endereço: enderecoId=%d, usuarioId=%d", id, usuarioId);
        return executar("atualizar endereço", () -> {
            Response erroAcesso = validarPropriedade(id, usuarioId);
            if (erroAcesso != null) {
                return erroAcesso;
            }
            service.atualizar(id, dto);
            LOG.infof("Endereço atualizado: enderecoId=%d, usuarioId=%d", id, usuarioId);
            return Response.noContent().build();
        });
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Excluindo endereço: enderecoId=%d, usuarioId=%d", id, usuarioId);
        return executar("excluir endereço", () -> {
            Response erroAcesso = validarPropriedade(id, usuarioId);
            if (erroAcesso != null) {
                return erroAcesso;
            }
            service.excluir(id);
            LOG.infof("Endereço excluído: enderecoId=%d, usuarioId=%d", id, usuarioId);
            return Response.noContent().build();
        });
    }

    private Response validarPropriedade(Long enderecoId, Long usuarioId) {
        EnderecoCliente endereco = service.buscarPorId(enderecoId);
        if (endereco == null) {
            LOG.warnf("Endereço não encontrado: enderecoId=%d, usuarioId=%d", enderecoId, usuarioId);
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        if (!endereco.getCliente().getUsuario().getId().equals(usuarioId)) {
            LOG.warnf("Tentativa de acesso a endereço de outro cliente: enderecoId=%d, usuarioId=%d",
                    enderecoId, usuarioId);
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        return null;
    }

    private Long getUsuarioIdLogado() {
        return Long.valueOf(jwt.getSubject());
    }

    private Response executar(String operacao, Supplier<Response> acao) {
        try {
            return acao.get();
        } catch (ValidationException | EntityNotFoundException e) {
            LOG.warnf("Falha ao %s", operacao);
            throw e;
        } catch (Exception e) {
            LOG.errorf(e, "Erro inesperado ao %s", operacao);
            throw e;
        }
    }
}
