package itmo.web4.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class HitResponse {
    private Long id;
    private String x;  
    private String y;
    private String r;
    private boolean hit;
    private String createdAt;
    private String username;

    public HitResponse() {
    }

    public HitResponse(Long id, BigDecimal x, BigDecimal y, BigDecimal r, boolean hit, Instant createdAt, String username) {
        this.id = id;
        this.x = x != null ? x.toPlainString() : null;
        this.y = y != null ? y.toPlainString() : null;
        this.r = r != null ? r.toPlainString() : null;
        this.hit = hit;
        this.createdAt = createdAt != null ? createdAt.toString() : null;
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getX() {
        return x;
    }

    public void setX(String x) {
        this.x = x;
    }

    public String getY() {
        return y;
    }

    public void setY(String y) {
        this.y = y;
    }

    public String getR() {
        return r;
    }

    public void setR(String r) {
        this.r = r;
    }

    public boolean isHit() {
        return hit;
    }

    public void setHit(boolean hit) {
        this.hit = hit;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}

