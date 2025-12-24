package itmo.web4.security;

import itmo.web4.domain.User;
import itmo.web4.dto.ErrorResponse;
import itmo.web4.service.AuthService;
import io.jsonwebtoken.JwtException;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;
import java.security.Principal;
import java.util.logging.Logger;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class JwtFilter implements ContainerRequestFilter {

    private static final Logger LOGGER = Logger.getLogger(JwtFilter.class.getName());

    @Inject
    private JwtService jwtService;

    @Inject
    private AuthService authService;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String path = requestContext.getUriInfo().getPath();
        if (isPublicPath(path) || "OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
            return;
        }

        String authHeader = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            abort(requestContext, Response.Status.UNAUTHORIZED, "Authorization header is missing or invalid");
            return;
        }

        String token = authHeader.substring("Bearer ".length());
        try {
            Long userId = jwtService.parseUserId(token);
            String username = jwtService.parseUsername(token);
            User user = authService.findById(userId);
            if (user == null) {
                abort(requestContext, Response.Status.UNAUTHORIZED, "User not found");
                return;
            }
            if (!authService.isTokenActive(userId, token)) {
                abort(requestContext, Response.Status.UNAUTHORIZED, "Сессия недействительна. Возможно, выполнен вход с другого устройства.");
                return;
            }
            setSecurityContext(requestContext, user, username);
            requestContext.setProperty("currentUser", user);
        } catch (JwtException | IllegalArgumentException e) {
            LOGGER.warning("JWT validation failed: " + e.getMessage());
            abort(requestContext, Response.Status.UNAUTHORIZED, "Invalid token");
        }
    }

    private boolean isPublicPath(String path) {
        LOGGER.info("Checking public path for: " + path);
        return path.equals("auth/register")
            || path.equals("auth/login")
            || path.equals("/auth/register")
            || path.equals("/auth/login")
            || path.startsWith("auth/")
            || path.startsWith("/auth/")
            || path.equals("health")
            || path.equals("/health")
            || path.startsWith("health/")
            || path.startsWith("/health/");
    }

    private void setSecurityContext(ContainerRequestContext requestContext, User user, String username) {
        SecurityContext original = requestContext.getSecurityContext();
        UserPrincipal principal = new UserPrincipal(user.getId(), username != null ? username : user.getUsername());
        SecurityContext securityContext = new SecurityContext() {
            @Override
            public Principal getUserPrincipal() {
                return principal;
            }

            @Override
            public boolean isUserInRole(String role) {
                return false;
            }

            @Override
            public boolean isSecure() {
                return original != null && original.isSecure();
            }

            @Override
            public String getAuthenticationScheme() {
                return "Bearer";
            }
        };
        requestContext.setSecurityContext(securityContext);
    }

    private void abort(ContainerRequestContext context, Response.Status status, String message) {
        context.abortWith(Response.status(status)
                .entity(new ErrorResponse(message))
                .build());
    }
}

