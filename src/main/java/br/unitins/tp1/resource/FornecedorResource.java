package br.unitins.tp1.resource;

import java.util.function.Supplier;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.FornecedorDTO;
import br.unitins.tp1.dto.FornecedorResponseDTO;
import br.unitins.tp1.exception.ConflitoException;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.service.FornecedorService;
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

@Path("/fornecedores")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FornecedorResource {

    private static final Logger LOG = Logger.getLogger(FornecedorResource.class);

    @Inject
    FornecedorService service;

    @GET
    public Response listar() {
        LOG.debug("Listando todos os fornecedores");
        return executar("listar fornecedores", () -> Response.ok(service.findAll().stream()
                .map(FornecedorResponseDTO::fromEntity)
                .toList()).build());
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Buscando fornecedor por id=%d", id);
        return executar("buscar fornecedor por id", () -> {
            Fornecedor fornecedor = service.findById(id);
            if (fornecedor == null) {
                LOG.warnf("Fornecedor não encontrado: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            return Response.ok(FornecedorResponseDTO.fromEntity(fornecedor)).build();
        });
    }

    @GET
    @Path("/nome/{nome}")
    public Response buscarPorNome(@PathParam("nome") String nome) {
        LOG.debugf("Buscando fornecedores por nome=%s", nome);
        return executar("buscar fornecedores por nome", () -> Response.ok(service.findByNome(nome).stream()
                .map(FornecedorResponseDTO::fromEntity)
                .toList()).build());
    }

    @POST
    @RolesAllowed("ADMIN")
    public Response inserir(@Valid FornecedorDTO dto) {
        LOG.debug("Inserindo novo fornecedor");
        return executar("inserir fornecedor", () -> {
            Fornecedor fornecedor = service.create(toEntity(dto));
            LOG.infof("Fornecedor criado: id=%d", fornecedor.getId());
            return Response.status(Response.Status.CREATED)
                    .entity(FornecedorResponseDTO.fromEntity(fornecedor)).build();
        });
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    public Response atualizar(@PathParam("id") Long id, @Valid FornecedorDTO dto) {
        LOG.debugf("Atualizando fornecedor: id=%d", id);
        return executar("atualizar fornecedor", () -> {
            if (service.findById(id) == null) {
                LOG.warnf("Fornecedor não encontrado para atualização: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            service.update(id, toEntity(dto));
            LOG.infof("Fornecedor atualizado: id=%d", id);
            return Response.noContent().build();
        });
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    public Response excluir(@PathParam("id") Long id) {
        LOG.debugf("Excluindo fornecedor: id=%d", id);
        return executar("excluir fornecedor", () -> {
            if (service.findById(id) == null) {
                LOG.warnf("Fornecedor não encontrado para exclusão: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            try {
                service.delete(id);
            } catch (ConflitoException e) {
                LOG.warnf("Exclusão recusada, fornecedor em uso: id=%d", id);
                throw e;
            }
            LOG.infof("Fornecedor excluído: id=%d", id);
            return Response.noContent().build();
        });
    }

    private Fornecedor toEntity(FornecedorDTO dto) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(dto.nome());
        fornecedor.setCnpj(dto.cnpj());
        fornecedor.setTelefone(dto.telefone());
        fornecedor.setEmail(dto.email());
        return fornecedor;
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
