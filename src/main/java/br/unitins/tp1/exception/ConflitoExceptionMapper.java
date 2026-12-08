package br.unitins.tp1.exception;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
@ApplicationScoped
public class ConflitoExceptionMapper implements ExceptionMapper<ConflitoException> {

    @Override
    public Response toResponse(ConflitoException exception) {
        ErrorResponse error = new ErrorResponse(
            "409",
            exception.getMessage()
        );
        return Response.status(Response.Status.CONFLICT)
                .entity(error)
                .build();
    }
}
