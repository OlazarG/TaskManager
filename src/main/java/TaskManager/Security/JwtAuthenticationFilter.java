package TaskManager.Security;

import TaskManager.Service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filtro JWT que se ejecuta en cada request
 * Valida tokens y configura el contexto de seguridad
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        try {
            // Extraer token de la request
            String token = extractTokenFromRequest(request);

            // Si no hay token, continuar sin autenticación
            if (token == null) {
                filterChain.doFilter(request, response);
                return;
            }

            // Validar token
            if (!jwtService.isTokenValid(token)) {
                log.warn("Token inválido recibido desde IP: {}", getClientIpAddress(request));
                filterChain.doFilter(request, response);
                return;
            }

            // Extraer información del usuario del token
            String username = jwtService.extractUsername(token);
            
            // Si ya hay autenticación en el contexto, no hacer nada
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                
                // Extraer roles del token
                @SuppressWarnings("unchecked")
                List<String> roles = (List<String>) jwtService.extractAllClaims(token).get("roles");
                
                // Convertir roles a authorities de Spring Security
                List<SimpleGrantedAuthority> authorities = roles.stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                        .collect(Collectors.toList());

                // Crear token de autenticación de Spring Security
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        username,
                        null, // No necesitamos la contraseña aquí
                        authorities
                );

                // Agregar detalles de la request
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Establecer autenticación en el contexto de seguridad
                SecurityContextHolder.getContext().setAuthentication(authToken);
                
                log.debug("Usuario autenticado: {} con roles: {}", username, roles);
            }

        } catch (Exception e) {
            log.error("Error en el filtro JWT: {}", e.getMessage(), e);
            // No interrumpir el flujo, solo loguear el error
        }

        // Continuar con el siguiente filtro
        filterChain.doFilter(request, response);
    }

    /**
     * Extraer token JWT de la request
     * Busca en header Authorization y en cookies
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        // 1. Buscar en header Authorization (para mobile apps)
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7); // Remover "Bearer "
        }

        // 2. Buscar en cookies (para web browsers)
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("jwt-token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return null; // No se encontró token
    }

    /**
     * Obtener IP del cliente (útil para logging de seguridad)
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    /**
     * Decidir si aplicar el filtro o no
     * No aplicar en endpoints públicos como /login
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        
        // No filtrar endpoints de autenticación
        return path.startsWith("/api/auth/") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/h2-console");
    }
}
