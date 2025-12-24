package itmo.web4.service;

import itmo.web4.domain.User;
import itmo.web4.dto.ServiceResult;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.ws.rs.core.Response;
import java.time.Instant;
import java.util.regex.Pattern;
import org.mindrot.jbcrypt.BCrypt;

@Stateless
public class AuthService {

    @PersistenceContext(unitName = "web4PU")
    private EntityManager em;

    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^[a-zA-Z0-9!@#$%^&*()_+\\-=\\[\\]{}|;':\",./<>?`~\\\\№]+$");

    public ServiceResult<User> register(String username, String password, String confirmPassword) {
        ServiceResult<Void> validationResult = validateCredentials(username, password);
        if (!validationResult.isSuccess()) {
            return ServiceResult.error(validationResult.getErrorMessage(), validationResult.getStatusCode());
        }
        
        if (confirmPassword != null && !confirmPassword.equals(password)) {
            return ServiceResult.error("Пароли не совпадают. Повторите попытку", Response.Status.BAD_REQUEST);
        }
        
        if (existsByUsername(username)) {
            return ServiceResult.error("Пользователь с таким именем уже существует", Response.Status.BAD_REQUEST);
        }

        User user = new User();
        user.setUsername(username);  
        user.setPasswordHash(hash(password));
        user.setCreatedAt(Instant.now());

        em.persist(user);
        return ServiceResult.success(user);
    }

    public ServiceResult<User> authenticate(String username, String password) {
        ServiceResult<Void> validationResult = validateCredentials(username, password);
        if (!validationResult.isSuccess()) {
            return ServiceResult.error(validationResult.getErrorMessage(), validationResult.getStatusCode());
        }
        
        User user = findByUsername(username);
        if (user == null) {
            return ServiceResult.error("Такого пользователя не существует.", Response.Status.UNAUTHORIZED);
        }
        
        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            return ServiceResult.error("Неверный пароль. Повторите попытку", Response.Status.UNAUTHORIZED);
        }
        
        return ServiceResult.success(user);
    }

    public User findById(Long id) {
        if (id == null) {
            return null;
        }
        return em.find(User.class, id);
    }

    public void setActiveToken(User user, String token) {
        user.setActiveToken(token);
        em.merge(user);
    }

    public boolean isTokenActive(Long userId, String token) {
        User user = findById(userId);
        if (user == null) {
            return false;
        }
        return token != null && token.equals(user.getActiveToken());
    }

    public void clearActiveToken(Long userId) {
        User user = findById(userId);
        if (user != null) {
            user.setActiveToken(null);
            em.merge(user);
        }
    }

    private boolean existsByUsername(String username) {
        return findByUsername(username) != null;
    }

    private User findByUsername(String username) {
        TypedQuery<User> query = em.createQuery("select u from User u where u.username = :u", User.class);
        query.setParameter("u", username);
        return query.getResultStream().findFirst().orElse(null);
    }

    private String hash(String raw) {
        return BCrypt.hashpw(raw, BCrypt.gensalt(10));
    }

    private ServiceResult<Void> validateCredentials(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return ServiceResult.error("Логин и пароль обязательны", Response.Status.BAD_REQUEST);
        }
        if (username.length() < 3 || username.length() > 50) {
            return ServiceResult.error("Длина логина должна быть от 3 до 50 символов", Response.Status.BAD_REQUEST);
        }
        if (password.length() < 6) {
            return ServiceResult.error("Пароль должен быть минимум 6 символов", Response.Status.BAD_REQUEST);
        }
        if (password.length() > 100) {
            return ServiceResult.error("Пароль слишком длинный (максимум 100 символов)", Response.Status.BAD_REQUEST);
        }
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            return ServiceResult.error("Пароль может содержать только цифры, английские буквы и специальные символы (!@#$%^&* и др.)", Response.Status.BAD_REQUEST);
        }
        return ServiceResult.success(null);
    }
}

