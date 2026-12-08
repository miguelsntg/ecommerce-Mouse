package br.unitins.tp1.resource;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.logging.Logger;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.CompraDetalheDTO;
import br.unitins.tp1.dto.CompraResumoDTO;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.Compra;
import br.unitins.tp1.service.CompraService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/compras")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class CompraResource {

    private static final Logger LOG = Logger.getLogger(CompraResource.class);

    @Inject
    CompraService service;

    @Inject
    JsonWebToken jwt;

    @POST
    public Response criar(@NotNull(message = "Os dados da compra devem ser informados") @Valid CompraDTO dto) {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Criando compra: usuarioId=%d, enderecoId=%d, itens=%d",
                usuarioId, dto.enderecoId(), Integer.valueOf(dto.itens().size()));
        try {
            Compra compra = service.criar(usuarioId, dto);
            LOG.infof("Compra criada: compraId=%d, usuarioId=%d, itens=%d",
                    compra.getId(), usuarioId, Integer.valueOf(compra.getItens().size()));
            return Response.status(Response.Status.CREATED)
                    .entity(CompraDetalheDTO.fromEntity(compra))
                    .build();
        } catch (ValidationException e) {
            if ("estoque".equals(e.getFieldName())) {
                LOG.warnf("Compra recusada por estoque insuficiente: usuarioId=%d", usuarioId);
            } else {
                LOG.warnf("Compra recusada por dados inválidos: usuarioId=%d, campo=%s", usuarioId, e.getFieldName());
            }
            throw e;
        } catch (EntityNotFoundException e) {
            LOG.warnf("Compra recusada (%s): usuarioId=%d, enderecoId=%d", e.getMessage(), usuarioId, dto.enderecoId());
            throw e;
        } catch (Exception e) {
            LOG.error("Falha inesperada na transação de compra", e);
            throw e;
        }
    }

    @GET
    public Response listar() {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Listando histórico de compras: usuarioId=%d", usuarioId);
        try {
            return Response.ok(service.listarPorUsuario(usuarioId).stream()
                    .map(CompraResumoDTO::fromEntity)
                    .toList())
                    .build();
        } catch (Exception e) {
            LOG.error("Erro inesperado ao listar histórico de compras", e);
            throw e;
        }
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Buscando compra: compraId=%d, usuarioId=%d", id, usuarioId);
        try {
            Compra compra = service.buscarPorId(id, usuarioId);
            if (compra == null) {
                // 404 tanto para compra inexistente quanto de outro cliente
                LOG.warnf("Compra não encontrada para o cliente: compraId=%d, usuarioId=%d", id, usuarioId);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            return Response.ok(CompraDetalheDTO.fromEntity(compra)).build();
        } catch (Exception e) {
            LOG.error("Erro inesperado ao buscar compra", e);
            throw e;
        }
    }

    private Long getUsuarioIdLogado() {
        return Long.valueOf(jwt.getSubject());
    }
}
