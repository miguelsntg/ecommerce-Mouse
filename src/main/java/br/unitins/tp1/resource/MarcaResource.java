package br.unitins.tp1.resource;

import java.util.function.Supplier;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.MarcaDTO;
import br.unitins.tp1.dto.MarcaResponseDTO;
import br.unitins.tp1.exception.ConflitoException;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.service.MarcaService;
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

@Path("/marcas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MarcaResource {

    private static final Logger LOG = Logger.getLogger(MarcaResource.class);

    @Inject
    MarcaService service;

    @GET
    public Response listar() {
        LOG.debug("Listando todas as marcas");
        return executar("listar marcas", () -> Response.ok(service.findAll().stream()
                .map(MarcaResponseDTO::fromEntity)
                .toList()).build());
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Buscando marca por id=%d", id);
        return executar("buscar marca por id", () -> {
            Marca marca = service.findById(id);
            if (marca == null) {
                LOG.warnf("Marca não encontrada: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            return Response.ok(MarcaResponseDTO.fromEntity(marca)).build();
        });
    }

    @GET
    @Path("/nome/{nome}")
    public Response buscarPorNome(@PathParam("nome") String nome) {
        LOG.debugf("Buscando marcas por nome=%s", nome);
        return executar("buscar marcas por nome", () -> Response.ok(service.findByNome(nome).stream()
                .map(MarcaResponseDTO::fromEntity)
                .toList()).build());
    }

    @POST
    @RolesAllowed("ADMIN")
    public Response inserir(@Valid MarcaDTO dto) {
        LOG.debug("Inserindo nova marca");
        return executar("inserir marca", () -> {
            Marca marca = service.create(toEntity(dto));
            LOG.infof("Marca criada: id=%d", marca.getId());
            return Response.status(Response.Status.CREATED)
                    .entity(MarcaResponseDTO.fromEntity(marca)).build();
        });
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    public Response atualizar(@PathParam("id") Long id, @Valid MarcaDTO dto) {
        LOG.debugf("Atualizando marca: id=%d", id);
        return executar("atualizar marca", () -> {
            if (service.findById(id) == null) {
                LOG.warnf("Marca não encontrada para atualização: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            service.update(id, toEntity(dto));
            LOG.infof("Marca atualizada: id=%d", id);
            return Response.noContent().build();
        });
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    public Response excluir(@PathParam("id") Long id) {
        LOG.debugf("Excluindo marca: id=%d", id);
        return executar("excluir marca", () -> {
            if (service.findById(id) == null) {
                LOG.warnf("Marca não encontrada para exclusão: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            try {
                service.delete(id);
            } catch (ConflitoException e) {
                LOG.warnf("Exclusão recusada, marca em uso: id=%d", id);
                throw e;
            }
            LOG.infof("Marca excluída: id=%d", id);
            return Response.noContent().build();
        });
    }

    private Marca toEntity(MarcaDTO dto) {
        Marca marca = new Marca();
        marca.setNome(dto.nome());
        marca.setPaisOrigem(dto.paisOrigem());
        return marca;
    }

    private Response executar(String operacao, Supplier<Response> acao) {
        try {
            return acao.get();
        } catch (ValidationException | EntityNotFoundException | ConflitoException e) {
            throw e;
        } catch (Exception e) {
            LOG.errorf(e, "Erro inesperado ao %s", operacao);
            throw e;
        }
    }
}
