package TaskManager.Model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class User {

    // Identificador unico del usuario
    private String username;
    
    // Contraseña del usuario (en produccion deberia estar hasheada)
    private String password;
    
    // Lista de roles del usuario (USER, ADMIN, etc.)
    private List<String> roles;
    
    // Informacion adicional del perfil
    private String email;
    private String fullName;
    private boolean enabled;
}
