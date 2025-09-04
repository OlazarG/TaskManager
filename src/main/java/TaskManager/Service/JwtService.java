package TaskManager.Service;

import TaskManager.Model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
@Slf4j
public class JwtService {

    // Clave secreta para firmar tokens (se cargará desde application.properties)
    @Value("${jwt.secret:defaultSecretKeyForDevelopmentOnlyNotForProduction}")
    private String secretKey;

    // Tiempo de expiración del token en milisegundos (24 horas por defecto)
    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration;

    /**
     * Generar token JWT para un usuario autenticado
     */
    public String generateToken(User user) {
        Map<String, Object> extraClaims = new HashMap<>();
        
        // Agregar información adicional al token
        extraClaims.put("roles", user.getRoles());
        extraClaims.put("email", user.getEmail());
        extraClaims.put("fullName", user.getFullName());
        extraClaims.put("enabled", user.isEnabled());
        
        return generateToken(extraClaims, user.getUsername());
    }

    /**
     * Generar token con claims personalizados
     */
    private String generateToken(Map<String, Object> extraClaims, String username) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + jwtExpiration);

        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expirationDate)
                .signWith(getSignInKey())
                .compact();
    }

    /**
     * Extraer username del token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extraer fecha de expiración
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extraer un claim específico del token
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extraer todos los claims del token
     */
    public Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(getSignInKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.error("Error al extraer claims del token: {}", e.getMessage());
            throw new RuntimeException("Token inválido", e);
        }
    }

    /**
     * Verificar si el token ha expirado
     */
    public boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date());
        } catch (Exception e) {
            log.error("Error al verificar expiración del token: {}", e.getMessage());
            return true; // Si hay error, consideramos el token como expirado
        }
    }

    /**
     * Validar token contra un usuario específico
     */
    public boolean isTokenValid(String token, String username) {
        try {
            final String tokenUsername = extractUsername(token);
            return (tokenUsername.equals(username)) && !isTokenExpired(token);
        } catch (Exception e) {
            log.error("Error al validar token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Validar token sin usuario específico
     */
    public boolean isTokenValid(String token) {
        try {
            return !isTokenExpired(token);
        } catch (Exception e) {
            log.error("Error al validar token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Obtener la clave de firma
     */
    private SecretKey getSignInKey() {
        // Convertir la clave secreta string a SecretKey
        byte[] keyBytes = secretKey.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Obtener información del usuario desde el token
     */
    public Map<String, Object> getUserInfoFromToken(String token) {
        Claims claims = extractAllClaims(token);
        Map<String, Object> userInfo = new HashMap<>();
        
        userInfo.put("username", claims.getSubject());
        userInfo.put("roles", claims.get("roles"));
        userInfo.put("email", claims.get("email"));
        userInfo.put("fullName", claims.get("fullName"));
        userInfo.put("enabled", claims.get("enabled"));
        userInfo.put("issuedAt", claims.getIssuedAt());
        userInfo.put("expiresAt", claims.getExpiration());
        
        return userInfo;
    }
}
