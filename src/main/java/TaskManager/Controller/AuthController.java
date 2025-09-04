package TaskManager.Controller;

import TaskManager.Dto.LoginRequest;
import TaskManager.Dto.LoginResponse;
import TaskManager.Model.User;
import TaskManager.Repository.UserRepository;
import TaskManager.Service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Controller para manejar autenticación de usuarios
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Endpoints para autenticación JWT")
public class AuthController {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    /**
     * Endpoint para login de usuarios
     * Recibe username y password, retorna JWT token
     */
    @Operation(summary = "Login de usuario", 
               description = "Autentica usuario y retorna token JWT. Soporta web (cookie) y mobile (payload)")
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletResponse response) {
        
        try {
            // Buscar usuario por username
            Optional<User> userOptional = userRepository.findByUsername(loginRequest.getUsername());
            
            if (userOptional.isEmpty()) {
                log.warn("Intento de login con username inexistente: {}", loginRequest.getUsername());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Credenciales inválidas");
            }
            
            User user = userOptional.get();
            
            // Verificar que el usuario esté habilitado
            if (!user.isEnabled()) {
                log.warn("Intento de login con usuario deshabilitado: {}", loginRequest.getUsername());
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Usuario deshabilitado");
            }
            
            // Verificar password (en producción usarías BCrypt)
            if (!user.getPassword().equals(loginRequest.getPassword())) {
                log.warn("Intento de login con password incorrecta para usuario: {}", loginRequest.getUsername());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Credenciales inválidas");
            }
            
            // Generar token JWT
            String token = jwtService.generateToken(user);
            
            // Crear cookie para web browsers
            Cookie jwtCookie = new Cookie("jwt-token", token);
            jwtCookie.setHttpOnly(true); // Seguridad: no accesible via JavaScript
            jwtCookie.setSecure(false); // En producción debería ser true (HTTPS)
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge(24 * 60 * 60); // 24 horas
            response.addCookie(jwtCookie);
            
            // Crear respuesta con token para mobile apps
            LoginResponse loginResponse = LoginResponse.builder()
                    .token(token)
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .roles(user.getRoles())
                    .message("Login exitoso")
                    .build();
            
            log.info("Login exitoso para usuario: {}", user.getUsername());
            return ResponseEntity.ok(loginResponse);
            
        } catch (Exception e) {
            log.error("Error durante el login: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error interno del servidor");
        }
    }

    /**
     * Endpoint para logout (limpia la cookie)
     */
    @Operation(summary = "Logout de usuario", 
               description = "Limpia el token JWT de las cookies")
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        try {
            // Limpiar cookie
            Cookie jwtCookie = new Cookie("jwt-token", null);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge(0); // Eliminar inmediatamente
            response.addCookie(jwtCookie);
            
            return ResponseEntity.ok("Logout exitoso");
            
        } catch (Exception e) {
            log.error("Error durante el logout: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error interno del servidor");
        }
    }
}
