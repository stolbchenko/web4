package itmo.web4.resource;

import itmo.web4.dto.ErrorResponse;
import jakarta.ejb.EJBException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {
    private static final Logger LOGGER = Logger.getLogger(GenericExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {
        Throwable cause = exception;
        if (exception instanceof EJBException && exception.getCause() != null) {
            cause = exception.getCause();
        }

        if (cause instanceof WebApplicationException) {
            WebApplicationException webEx = (WebApplicationException) cause;
            String message = webEx.getMessage() != null ? webEx.getMessage() : "Bad request";
            LOGGER.log(Level.WARNING, "WebApplicationException: " + message, webEx);
            return Response.status(webEx.getResponse().getStatus())
                    .entity(new ErrorResponse(message))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        LOGGER.log(Level.SEVERE, "Unhandled error", exception);
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Internal server error"))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}

