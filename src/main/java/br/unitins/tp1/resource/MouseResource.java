package br.unitins.tp1.resource;

import java.util.function.Supplier;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.MouseDTO;
import br.unitins.tp1.dto.MouseResponseDTO;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.BaseCarregamento;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.model.Mouse;
import br.unitins.tp1.model.MouseErgonomico;
import br.unitins.tp1.model.MouseGamer;
import br.unitins.tp1.model.MousePadrao;
import br.unitins.tp1.model.Sensor;
import br.unitins.tp1.model.TipoMouse;
import br.unitins.tp1.service.FornecedorService;
import br.unitins.tp1.service.MarcaService;
import br.unitins.tp1.service.MouseService;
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

@Path("/mouses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MouseResource {

    private static final Logger LOG = Logger.getLogger(MouseResource.class);

    @Inject
    MouseService service;
    @Inject
    FornecedorService fornecedorService;
    @Inject
    MarcaService marcaService;
    @Inject
    SensorService sensorService;

    @GET
    public Response listar() {
        LOG.debug("Listando todos os mouses");
        return executar("listar mouses", () -> Response.ok(service.findAll().stream()
                .map(MouseResponseDTO::fromEntity)
                .toList()).build());
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Buscando mouse por id=%d", id);
        return executar("buscar mouse por id", () -> {
            Mouse mouse = service.findById(id);
            if (mouse == null) {
                LOG.warnf("Mouse não encontrado: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            return Response.ok(MouseResponseDTO.fromEntity(mouse)).build();
        });
    }

    @GET
    @Path("/marca/{marca}")
    public Response buscarPorMarca(@PathParam("marca") String marca) {
        LOG.debugf("Buscando mouses por marca=%s", marca);
        return executar("buscar mouses por marca", () -> Response.ok(
                service.findByMarca(marca).stream().map(MouseResponseDTO::fromEntity).toList()).build());
    }

    @GET
    @Path("/modelo/{modelo}")
    public Response buscarPorModelo(@PathParam("modelo") String modelo) {
        LOG.debugf("Buscando mouses por modelo=%s", modelo);
        return executar("buscar mouses por modelo", () -> Response.ok(
                service.findByModelo(modelo).stream().map(MouseResponseDTO::fromEntity).toList()).build());
    }

    @POST
    @RolesAllowed("ADMIN")
    public Response inserir(@Valid MouseDTO dto) {
        LOG.debugf("Inserindo mouse: marcaId=%d, fornecedorId=%d, sensorId=%d",
                dto.marcaId(), dto.fornecedorId(), dto.sensorId());
        return executar("inserir mouse", () -> {
            Mouse mouse = service.create(toEntity(dto));
            LOG.infof("Mouse criado: id=%d", mouse.getId());
            return Response.status(Response.Status.CREATED).entity(MouseResponseDTO.fromEntity(mouse)).build();
        });
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    public Response atualizar(@PathParam("id") Long id, @Valid MouseDTO dto) {
        LOG.debugf("Atualizando mouse: id=%d", id);
        return executar("atualizar mouse", () -> {
            Mouse existente = service.findById(id);
            if (existente == null) {
                LOG.warnf("Mouse não encontrado para atualização: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }

            Mouse mouse = toEntity(dto);
            if (existente.getClass() != mouse.getClass()) {
                LOG.warnf("Tentativa de alterar tipo do mouse: id=%d", id);
                throw new ValidationException("tipo", "O tipo do mouse não pode ser alterado após a criação");
            }

            service.update(id, mouse);
            LOG.infof("Mouse atualizado: id=%d", id);
            return Response.noContent().build();
        });
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    public Response excluir(@PathParam("id") Long id) {
        LOG.debugf("Excluindo mouse: id=%d", id);
        return executar("excluir mouse", () -> {
            if (service.findById(id) == null) {
                LOG.warnf("Mouse não encontrado para exclusão: id=%d", id);
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            service.delete(id);
            LOG.infof("Mouse excluído: id=%d", id);
            return Response.noContent().build();
        });
    }

    private Mouse toEntity(MouseDTO dto) {
        TipoMouse tipo = dto.tipo() == null ? TipoMouse.PADRAO : dto.tipo();
        Mouse mouse = switch (tipo) {
            case PADRAO -> new MousePadrao();
            case GAMER -> {
                if (dto.dpiMaximo() == null || dto.taxaPollingHz() == null) {
                    LOG.warnf("Validação falhou para mouse gamer: dpiMaximo ou taxaPollingHz ausente");
                    throw new ValidationException("dpiMaximo", "DPI máximo e taxa de polling são obrigatórios para mouse gamer");
                }
                MouseGamer gamer = new MouseGamer();
                gamer.setDpiMaximo(dto.dpiMaximo());
                gamer.setTaxaPollingHz(dto.taxaPollingHz());
                yield gamer;
            }
            case ERGONOMICO -> {
                if (dto.vertical() == null) {
                    LOG.warnf("Validação falhou para mouse ergonômico: campo vertical ausente");
                    throw new ValidationException("vertical", "Informe se o mouse ergonômico é vertical");
                }
                MouseErgonomico ergonomico = new MouseErgonomico();
                ergonomico.setVertical(dto.vertical());
                yield ergonomico;
            }
        };

        mouse.setModelo(dto.modelo());
        mouse.setPreco(dto.preco());
        mouse.setEstoque(dto.estoque());
        mouse.setTipoSwitch(dto.tipoSwitch());

        Marca marca = marcaService.findById(dto.marcaId());
        if (marca == null) {
            LOG.warnf("Marca não encontrada na validação de mouse: marcaId=%d", dto.marcaId());
            throw new ValidationException("marcaId", "Marca não encontrada");
        }
        mouse.setMarca(marca);

        Fornecedor fornecedor = fornecedorService.findById(dto.fornecedorId());
        if (fornecedor == null) {
            LOG.warnf("Fornecedor não encontrado na validação de mouse: fornecedorId=%d", dto.fornecedorId());
            throw new ValidationException("fornecedorId", "Fornecedor não encontrado");
        }
        mouse.setFornecedor(fornecedor);

        Sensor sensor = sensorService.findById(dto.sensorId());
        if (sensor == null) {
            LOG.warnf("Sensor não encontrado na validação de mouse: sensorId=%d", dto.sensorId());
            throw new ValidationException("sensorId", "Sensor não encontrado");
        }
        mouse.setSensor(sensor);

        if (dto.baseCarregamento() != null) {
            BaseCarregamento base = new BaseCarregamento();
            base.setModelo(dto.baseCarregamento().modelo());
            base.setPotenciaWatts(dto.baseCarregamento().potenciaWatts());
            base.setTipoConexao(dto.baseCarregamento().tipoConexao());
            mouse.setBaseCarregamento(base);
        }
        return mouse;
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
