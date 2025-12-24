package itmo.web4.resource;

import itmo.web4.domain.User;
import itmo.web4.dto.AuthRequest;
import itmo.web4.dto.AuthResponse;
import itmo.web4.dto.ServiceResult;
import itmo.web4.service.AuthService;
import itmo.web4.security.JwtService;
import itmo.web4.security.UserPrincipal;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    private AuthService authService;

    @Inject
    private JwtService jwtService;

    @Context
    private SecurityContext securityContext;

    @POST
    @Path("/register")
    public Response register(AuthRequest request) {
        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new itmo.web4.dto.ErrorResponse("Request body is required"))
                    .build();
        }
        
        ServiceResult<User> result = authService.register(request.getUsername(), request.getPassword(), request.getConfirmPassword());
        if (!result.isSuccess()) {
            throw new WebApplicationException(result.getErrorMessage(), result.getStatusCode());
        }
        
        User user = result.getData();
        String token = jwtService.generateToken(user.getId(), user.getUsername());
        authService.setActiveToken(user, token);
        return Response.ok(new AuthResponse(user.getUsername(), token)).build();
    }

    @POST
    @Path("/login")
    public Response login(AuthRequest request) {
        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new itmo.web4.dto.ErrorResponse("Request body is required"))
                    .build();
        }
        
        ServiceResult<User> result = authService.authenticate(request.getUsername(), request.getPassword());
        if (!result.isSuccess()) {
            throw new WebApplicationException(result.getErrorMessage(), result.getStatusCode());
        }
        
        User user = result.getData();
        String token = jwtService.generateToken(user.getId(), user.getUsername());
        authService.setActiveToken(user, token);
        return Response.ok(new AuthResponse(user.getUsername(), token)).build();
    }

    @POST
    @Path("/logout")
    public Response logout() {
        if (securityContext != null && securityContext.getUserPrincipal() instanceof UserPrincipal) {
            UserPrincipal principal = (UserPrincipal) securityContext.getUserPrincipal();
            authService.clearActiveToken(principal.getUserId());
        }
        return Response.ok(new itmo.web4.dto.ErrorResponse("Logged out")).build();
    }
}

