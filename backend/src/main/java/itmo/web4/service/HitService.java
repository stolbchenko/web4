package itmo.web4.service;

import itmo.web4.domain.Hit;
import itmo.web4.domain.User;
import itmo.web4.dto.ServiceResult;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Stateless
public class HitService {

    @PersistenceContext(unitName = "web4PU")
    private EntityManager em;

    public ServiceResult<Hit> record(User user, BigDecimal x, BigDecimal y, BigDecimal r) {
        ServiceResult<Void> validationResult = validateInput(x, y, r);
        if (!validationResult.isSuccess()) {
            return ServiceResult.error(validationResult.getErrorMessage(), validationResult.getStatusCode());
        }
        
        boolean isHit = GeometryChecker.isInside(x, y, r);

        Hit hit = new Hit();
        hit.setUser(user);
        hit.setX(x);
        hit.setY(y);
        hit.setR(r);
        hit.setHit(isHit);
        hit.setCreatedAt(Instant.now());

        em.persist(hit);
        return ServiceResult.success(hit);
    }

    public List<Hit> findHistory() {
        return em.createQuery("select h from Hit h join fetch h.user order by h.createdAt desc", Hit.class)
                .getResultList();
    }

    public void deleteUserHits(User user) {
        em.createQuery("delete from Hit h where h.user = :user")
                .setParameter("user", user)
                .executeUpdate();
    }

    public ServiceResult<Hit> update(Long hitId, User user, BigDecimal x, BigDecimal y) {
        Hit hit = em.find(Hit.class, hitId);
        if (hit == null) {
            return ServiceResult.error("Точка не найдена", Response.Status.NOT_FOUND);
        }
        if (!hit.getUser().getId().equals(user.getId())) {
            return ServiceResult.error("Вы можете редактировать только свои точки", Response.Status.FORBIDDEN);
        }
        
        // Валидация только x и y (r не меняется)
        if (x == null || y == null) {
            return ServiceResult.error("x, y are required", Response.Status.BAD_REQUEST);
        }
        if (x.compareTo(bd("-2")) < 0 || x.compareTo(bd("2")) > 0) {
            return ServiceResult.error("X должен быть в диапазоне [-2; 2]", Response.Status.BAD_REQUEST);
        }
        if (y.compareTo(bd("-5")) <= 0 || y.compareTo(bd("5")) >= 0) {
            return ServiceResult.error("Y должен быть в диапазоне (-5; 5)", Response.Status.BAD_REQUEST);
        }
        
        // Пересчитываем попадание с новыми координатами и старым R
        boolean isHit = GeometryChecker.isInside(x, y, hit.getR());
        
        hit.setX(x);
        hit.setY(y);
        hit.setHit(isHit);
        
        em.merge(hit);
        return ServiceResult.success(hit);
    }

    private ServiceResult<Void> validateInput(BigDecimal x, BigDecimal y, BigDecimal r) {
        if (x == null || y == null || r == null) {
            return ServiceResult.error("x, y, r are required", Response.Status.BAD_REQUEST);
        }

        BigDecimal[] allowedR = {
                bd("-2"), bd("-1.5"), bd("-1"), bd("-0.5"), bd("0"),
                bd("0.5"), bd("1"), bd("1.5"), bd("2")
        };

        if (x.compareTo(bd("-2")) < 0 || x.compareTo(bd("2")) > 0) {
            return ServiceResult.error("X должен быть в диапазоне [-2; 2]", Response.Status.BAD_REQUEST);
        }
        if (y.compareTo(bd("-5")) <= 0 || y.compareTo(bd("5")) >= 0) {
            return ServiceResult.error("Y должен быть в диапазоне (-5; 5)", Response.Status.BAD_REQUEST);
        }
        if (!isAllowed(r, allowedR)) {
            return ServiceResult.error("R должен быть из списка {-2,-1.5,-1,-0.5,0,0.5,1,1.5,2}", Response.Status.BAD_REQUEST);
        }
        
        return ServiceResult.success(null);
    }

    private boolean isAllowed(BigDecimal value, BigDecimal[] allowed) {
        for (BigDecimal v : allowed) {
            if (value.compareTo(v) == 0) {
                return true;
            }
        }
        return false;
    }

    private BigDecimal bd(String v) {
        return new BigDecimal(v);
    }
}

