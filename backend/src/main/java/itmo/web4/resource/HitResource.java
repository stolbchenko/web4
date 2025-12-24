package itmo.web4.resource;

import itmo.web4.domain.Hit;
import itmo.web4.domain.User;
import itmo.web4.dto.ErrorResponse;
import itmo.web4.dto.HitRequest;
import itmo.web4.dto.HitResponse;
import itmo.web4.dto.HitUpdateRequest;
import itmo.web4.dto.ServiceResult;
import itmo.web4.security.UserPrincipal;
import itmo.web4.service.AuthService;
import itmo.web4.service.HitService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.math.BigDecimal;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Path("/points")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class HitResource {

    @Inject
    private HitService hitService;

    @Inject
    private AuthService authService;

    @Context
    private SecurityContext securityContext;

    @GET
    public List<HitResponse> list() {
        requireUser(); // проверяем авторизацию
        return hitService.findHistory()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @POST
    public Response create(HitRequest request) {
        if (request == null || request.getX() == null || request.getY() == null || request.getR() == null) {
            throw new WebApplicationException("x, y, r are required", Response.Status.BAD_REQUEST);
        }
        User user = requireUser();
        try {
            BigDecimal x = parseDecimal(request.getX());
            BigDecimal y = parseDecimal(request.getY());
            BigDecimal r = parseDecimal(request.getR());
            
            ServiceResult<Hit> result = hitService.record(user, x, y, r);
            if (!result.isSuccess()) {
                throw new WebApplicationException(result.getErrorMessage(), result.getStatusCode());
            }
            
            Hit hit = result.getData();
            return Response.ok(toDto(hit)).build();
        } catch (NumberFormatException ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("x, y, r must be numbers (dot or comma accepted)"))
                    .build();
        }
    }

    @DELETE
    public Response deleteMyHits() {
        User user = requireUser();
        hitService.deleteUserHits(user);
        return Response.ok(new ErrorResponse("Ваши точки удалены")).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, HitUpdateRequest request) {
        if (request == null || request.getX() == null || request.getY() == null) {
            throw new WebApplicationException("x, y are required", Response.Status.BAD_REQUEST);
        }
        User user = requireUser();
        try {
            BigDecimal x = parseDecimal(request.getX());
            BigDecimal y = parseDecimal(request.getY());
            
            ServiceResult<Hit> result = hitService.update(id, user, x, y);
            if (!result.isSuccess()) {
                throw new WebApplicationException(result.getErrorMessage(), result.getStatusCode());
            }
            
            return Response.ok(toDto(result.getData())).build();
        } catch (NumberFormatException ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("x, y must be numbers"))
                    .build();
        }
    }

    private User requireUser() {
        if (securityContext == null || securityContext.getUserPrincipal() == null) {
            throw new WebApplicationException("Unauthorized", Response.Status.UNAUTHORIZED);
        }
        UserPrincipal principal = (UserPrincipal) securityContext.getUserPrincipal();
        User user = authService.findById(principal.getUserId());
        if (user == null) {
            throw new WebApplicationException("Unauthorized", Response.Status.UNAUTHORIZED);
        }
        return user;
    }

    private HitResponse toDto(Hit hit) {
        String username = hit.getUser() != null ? hit.getUser().getUsername() : null;
        return new HitResponse(
                hit.getId(),
                hit.getX(),
                hit.getY(),
                hit.getR(),
                hit.isHit(),
                hit.getCreatedAt(),
                username
        );
    }

    private BigDecimal parseDecimal(String raw) {
        if (raw == null) {
            throw new NumberFormatException("null");
        }
        String normalized = raw.trim();
        if (normalized.isEmpty()) {
            throw new NumberFormatException("empty");
        }
        DecimalFormatSymbols dfs = DecimalFormatSymbols.getInstance(Locale.ROOT);
        char comma = ',';
        char dot = dfs.getDecimalSeparator();
        normalized = normalized.replace(comma, dot);
        return new BigDecimal(normalized);
    }
}

