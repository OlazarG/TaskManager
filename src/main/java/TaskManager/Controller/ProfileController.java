package TaskManager.Controller;

import TaskManager.Service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller para endpoints protegidos que requieren autenticacion
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Profile", description = "Endpoints protegidos para perfil de usuario")
public class ProfileController {

    private final JwtService jwtService;

    /**
     * Endpoint protegido que retorna informacion del usuario autenticado
     */
    @Operation(summary = "Obtener perfil del usuario", 
               description = "Endpoint protegido que requiere token JWT válido",
               security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(HttpServletRequest request) {
        try {
            // Obtener autenticacion del contexto de seguridad
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("No autenticado");
            }

            // Extraer token para obtener informacion completa
            String token = extractTokenFromRequest(request);
            if (token == null) {
                return ResponseEntity.status(401).body("Token no encontrado");
            }

            // Obtener informacion del usuario desde el token
            Map<String, Object> userInfo = jwtService.getUserInfoFromToken(token);
            
            // Agregar informacion de la autenticacion actual
            Map<String, Object> profileInfo = new HashMap<>(userInfo);
            profileInfo.put("authenticatedAs", authentication.getName());
            profileInfo.put("authorities", authentication.getAuthorities());
            profileInfo.put("authenticated", authentication.isAuthenticated());

            log.info("Perfil consultado por usuario: {}", authentication.getName());
            return ResponseEntity.ok(profileInfo);
            
        } catch (Exception e) {
            log.error("Error al obtener perfil: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Error interno del servidor");
        }
    }

    /**
     * Endpoint que requiere rol de ADMIN
     */
    @Operation(summary = "Endpoint solo para administradores",
               description = "Requiere rol ADMIN",
               security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> adminOnly() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Acceso autorizado - Eres administrador");
        response.put("user", authentication.getName());
        response.put("authorities", authentication.getAuthorities());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint que requiere rol de USER
     */
    @Operation(summary = "Endpoint para usuarios",
               description = "Requiere rol USER",
               security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> userOnly() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Acceso autorizado - Eres usuario");
        response.put("user", authentication.getName());
        response.put("authorities", authentication.getAuthorities());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Extraer token de la request (header o cookie)
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        // Buscar en header Authorization
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        // Buscar en cookies
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("jwt-token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return null;
    }
}
