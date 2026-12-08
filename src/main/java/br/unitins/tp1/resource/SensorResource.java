package br.unitins.tp1.resource;

import java.util.function.Supplier;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.SensorDTO;
import br.unitins.tp1.dto.SensorResponseDTO;
import br.unitins.tp1.exception.ConflitoException;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.Sensor;
import br.unitins.tp1.service.SensorService;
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

@Path("/sensores")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    private static final Logger LOG = Logger.getLogger(SensorResource.class);

    @Inject
    SensorService service;

    @GET
    public Response listar() {
        LOG.debug("Listando todos os sensores");
        return executar("listar sensores", () -> Response.ok(service.findAll().stream()
                .map(SensorResponseDTO::fromEntity)
                .toList()).build());
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Buscando sensor por id=%d", id);
        return executar("buscar sensor por id", () -> {
            Sensor sensor = service.findById(id);
            if (sensor == null) {
                LOG.warnf("Sensor não encontrado: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            return Response.ok(SensorResponseDTO.fromEntity(sensor)).build();
        });
    }

    @GET
    @Path("/nome/{nome}")
    public Response buscarPorNome(@PathParam("nome") String nome) {
        LOG.debugf("Buscando sensores por nome=%s", nome);
        return executar("buscar sensores por nome", () -> Response.ok(service.findByNome(nome).stream()
                .map(SensorResponseDTO::fromEntity)
                .toList()).build());
    }

    @POST
    @RolesAllowed("ADMIN")
    public Response inserir(@Valid SensorDTO dto) {
        LOG.debug("Inserindo novo sensor");
        return executar("inserir sensor", () -> {
            Sensor sensor = service.create(toEntity(dto));
            LOG.infof("Sensor criado: id=%d", sensor.getId());
            return Response.status(Response.Status.CREATED)
                    .entity(SensorResponseDTO.fromEntity(sensor)).build();
        });
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    public Response atualizar(@PathParam("id") Long id, @Valid SensorDTO dto) {
        LOG.debugf("Atualizando sensor: id=%d", id);
        return executar("atualizar sensor", () -> {
            if (service.findById(id) == null) {
                LOG.warnf("Sensor não encontrado para atualização: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            service.update(id, toEntity(dto));
            LOG.infof("Sensor atualizado: id=%d", id);
            return Response.noContent().build();
        });
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    public Response excluir(@PathParam("id") Long id) {
        LOG.debugf("Excluindo sensor: id=%d", id);
        return executar("excluir sensor", () -> {
            if (service.findById(id) == null) {
                LOG.warnf("Sensor não encontrado para exclusão: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            try {
                service.delete(id);
            } catch (ConflitoException e) {
                LOG.warnf("Exclusão recusada, sensor em uso: id=%d", id);
                throw e;
            }
            LOG.infof("Sensor excluído: id=%d", id);
            return Response.noContent().build();
        });
    }

    private Sensor toEntity(SensorDTO dto) {
        Sensor sensor = new Sensor();
        sensor.setNome(dto.nome());
        sensor.setFabricante(dto.fabricante());
        return sensor;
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
