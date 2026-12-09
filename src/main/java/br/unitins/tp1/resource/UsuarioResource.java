package br.unitins.tp1.resource;

import java.util.function.Supplier;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.logging.Logger;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.UsuarioCompletoDTO;
import br.unitins.tp1.dto.UsuarioPerfilResponseDTO;
import br.unitins.tp1.dto.UsuarioSimplesDTO;
import br.unitins.tp1.dto.UsuarioUpdateDTO;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.service.UsuarioService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    private static final Logger LOG = Logger.getLogger(UsuarioResource.class);

    @Inject
    UsuarioService service;

    @Inject
    JsonWebToken jwt;

    @POST
    @PermitAll
    public Response cadastrarSimples(@Valid UsuarioSimplesDTO dto) {
        LOG.debug("Iniciando cadastro simples de usuário");
        return executar("cadastrar usuário", () -> {
            Cliente cliente = service.cadastrarSimples(dto);
            LOG.infof("Usuário cadastrado (simples): usuarioId=%d", cliente.getUsuario().getId());
            return Response.status(Response.Status.CREATED)
                    .entity(UsuarioPerfilResponseDTO.fromEntity(cliente))
                    .build();
        });
    }

    @POST
    @Path("/completo")
    @PermitAll
    public Response cadastrarCompleto(@Valid UsuarioCompletoDTO dto) {
        LOG.debug("Iniciando cadastro completo de usuário");
        return executar("cadastrar usuário completo", () -> {
            Cliente cliente = service.cadastrarCompleto(dto);
            LOG.infof("Usuário cadastrado (completo): usuarioId=%d", cliente.getUsuario().getId());
            return Response.status(Response.Status.CREATED)
                    .entity(UsuarioPerfilResponseDTO.fromEntity(cliente))
                    .build();
        });
    }

    @GET
    @Path("/me")
    @RolesAllowed("CLIENTE")
    public Response buscarPerfil() {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Consultando perfil do usuário: usuarioId=%d", usuarioId);
        return executar("consultar perfil", () -> {
            Cliente cliente = service.buscarPerfil(usuarioId);
            return Response.ok(UsuarioPerfilResponseDTO.fromEntity(cliente)).build();
        });
    }

    @PUT
    @Path("/me")
    @RolesAllowed("CLIENTE")
    public Response atualizarPerfil(@Valid UsuarioUpdateDTO dto) {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Atualizando perfil do usuário: usuarioId=%d", usuarioId);
        return executar("atualizar perfil", () -> {
            service.atualizarDados(usuarioId, dto);
            LOG.infof("Dados do usuário atualizados: usuarioId=%d", usuarioId);
            return Response.noContent().build();
        });
    }

    @PATCH
    @Path("/me/senha")
    @RolesAllowed({"ADMIN", "CLIENTE"})
    public Response alterarSenha(@Valid AlterarSenhaDTO dto) {
        Long usuarioId = getUsuarioIdLogado();
        LOG.debugf("Alterando senha do usuário: usuarioId=%d", usuarioId);
        return executar("alterar senha", () -> {
            service.alterarSenha(usuarioId, dto);
            LOG.infof("Senha alterada com sucesso: usuarioId=%d", usuarioId);
            return Response.noContent().build();
        });
    }

    private Long getUsuarioIdLogado() {
        return Long.valueOf(jwt.getSubject());
    }

    private Response executar(String operacao, Supplier<Response> acao) {
        try {
            return acao.get();
        } catch (ValidationException e) {
            LOG.warnf("Falha de validação ao %s: campo=%s", operacao, e.getFieldName());
            throw e;
        } catch (EntityNotFoundException e) {
            LOG.warnf("Recurso não encontrado ao %s", operacao);
            throw e;
        } catch (Exception e) {
            LOG.errorf(e, "Erro inesperado ao %s", operacao);
            throw e;
        }
    }
}
