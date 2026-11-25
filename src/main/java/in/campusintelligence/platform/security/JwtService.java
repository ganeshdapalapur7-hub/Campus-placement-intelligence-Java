package in.campusintelligence.platform.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class JwtService {
    private static final String HEADER = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";
    private final ObjectMapper mapper;
    private final byte[] secret;
    private final long ttlSeconds;
    public JwtService(ObjectMapper mapper,
                      @Value("${app.security.jwt-secret}") String secret,
                      @Value("${app.security.jwt-ttl-seconds:43200}") long ttlSeconds) {
        this.mapper = mapper;
        String configuredSecret = secret == null ? "" : secret.trim();
        if (configuredSecret.isEmpty()) {
            throw new IllegalArgumentException("APP_JWT_SECRET must be configured; no default secret is permitted.");
        }
        this.secret = configuredSecret.getBytes(StandardCharsets.UTF_8);
        this.ttlSeconds = ttlSeconds;
        if (this.secret.length < 32) {
            throw new IllegalArgumentException("APP_JWT_SECRET must be at least 32 bytes.");
        }
        if (ttlSeconds <= 0) {
            throw new IllegalArgumentException("APP_JWT_TTL_SECONDS must be greater than zero.");
        }
    }
    public String issue(PlatformUser user) {
        try {
            long now = Instant.now().getEpochSecond();
            Map<String,Object> claims = new LinkedHashMap<>(); claims.put("sub", user.getEmail()); claims.put("role", user.getRole().name());
            claims.put("iat", now); claims.put("exp", now + ttlSeconds);
            String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(mapper.writeValueAsBytes(claims));
            String unsigned = HEADER + "." + payload;
            return unsigned + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(sign(unsigned));
        } catch (Exception ex) { throw new IllegalStateException("Could not issue access token.", ex); }
    }
    public String extractUsername(String token) {
        try {
            String[] parts = token.split("\\."); if (parts.length != 3 || !HEADER.equals(parts[0])) return null;
            String unsigned = parts[0] + "." + parts[1];
            byte[] supplied = Base64.getUrlDecoder().decode(parts[2]);
            if (!java.security.MessageDigest.isEqual(sign(unsigned), supplied)) return null;
            @SuppressWarnings("unchecked") Map<String,Object> claims = mapper.readValue(Base64.getUrlDecoder().decode(parts[1]), Map.class);
            Object expiry = claims.get("exp"); Object subject = claims.get("sub");
            if (!(expiry instanceof Number n) || n.longValue() <= Instant.now().getEpochSecond()) return null;
            return subject instanceof String s ? s : null;
        } catch (Exception ex) { return null; }
    }
    public long getTtlSeconds(){return ttlSeconds;}
    private byte[] sign(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
    }
}
