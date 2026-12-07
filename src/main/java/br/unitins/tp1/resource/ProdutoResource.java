package br.unitins.tp1.resource;

import java.util.function.Supplier;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.FiltroProdutoDTO;
import br.unitins.tp1.dto.MouseDetalheDTO;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.service.VitrineService;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// Vitrine pública: busca de produtos e página do produto (sem token)
@Path("/produtos")
@Produces(MediaType.APPLICATION_JSON)
@PermitAll
public class ProdutoResource {

    private static final Logger LOG = Logger.getLogger(ProdutoResource.class);

    @Inject
    VitrineService service;

    @GET
    public Response buscar(
            @QueryParam("nome") String nome,
            @QueryParam("marca") String marca,
            @QueryParam("tipo") String tipo,
            @QueryParam("precoMin") String precoMin,
            @QueryParam("precoMax") String precoMax,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        LOG.debugf("Buscando produtos: nome=%s, marca=%s, tipo=%s, precoMin=%s, precoMax=%s, page=%d, size=%d",
                nome, marca, tipo, precoMin, precoMax, page, size);
        return executar("buscar produtos", () -> {
            FiltroProdutoDTO filtro = new FiltroProdutoDTO(nome, marca, tipo, precoMin, precoMax);
            return Response.ok(service.buscarProdutos(filtro, page, size)).build();
        });
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Buscando produto por id=%d", id);
        return executar("buscar produto por id", () -> {
            MouseDetalheDTO produto = service.buscarProdutoPorId(id);
            if (produto == null) {
                LOG.warnf("Produto não encontrado: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            return Response.ok(produto).build();
        });
    }

    private Response executar(String operacao, Supplier<Response> acao) {
        try {
            return acao.get();
        } catch (ValidationException e) {
            LOG.warnf("Busca de produtos rejeitada: campo=%s", e.getFieldName());
            throw e;
        } catch (EntityNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOG.errorf(e, "Erro inesperado ao %s", operacao);
            throw e;
        }
    }
}
