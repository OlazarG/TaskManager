package TaskManager.Repository;

import TaskManager.Model.User;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;


@Repository
public class UserRepository {

    // Map para almacenar usuarios en memoria (thread-safe)
    private final Map<String, User> users = new ConcurrentHashMap<>();

    public UserRepository() {
        // Inicializar usuarios de prueba
        initializeTestUsers();
    }

    /**
     * Buscar usuario por username
     */
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    /**
     * Obtener todos los usuarios
     */
    public List<User> findAll() {
        return List.copyOf(users.values());
    }

    /**
     * Guardar o actualizar usuario
     */
    public User save(User user) {
        users.put(user.getUsername(), user);
        return user;
    }

    /**
     * Verificar si existe un usuario
     */
    public boolean existsByUsername(String username) {
        return users.containsKey(username);
    }

    /**
     * Inicializar usuarios de prueba en memoria
     */
    private void initializeTestUsers() {
        // Usuario administrador
        User admin = User.builder()
                .username("admin")
                .password("admin123") // En produccion usar BCrypt
                .roles(List.of("ADMIN", "USER"))
                .email("admin@taskmanager.com")
                .fullName("Administrador Sistema")
                .enabled(true)
                .build();

        // Usuario normal
        User user = User.builder()
                .username("user")
                .password("user123")
                .roles(List.of("USER"))
                .email("user@taskmanager.com")
                .fullName("Usuario Normal")
                .enabled(true)
                .build();

        // Usuario manager
        User manager = User.builder()
                .username("manager")
                .password("manager123")
                .roles(List.of("MANAGER", "USER"))
                .email("manager@taskmanager.com")
                .fullName("Manager Proyectos")
                .enabled(true)
                .build();

        // Usuario deshabilitado para testing
        User disabled = User.builder()
                .username("disabled")
                .password("disabled123")
                .roles(List.of("USER"))
                .email("disabled@taskmanager.com")
                .fullName("Usuario Deshabilitado")
                .enabled(false)
                .build();

        // Guardar usuarios en memoria
        save(admin);
        save(user);
        save(manager);
        save(disabled);
    }
}
