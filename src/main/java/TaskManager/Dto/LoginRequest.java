package TaskManager.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para recibir credenciales de login
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {

    @JsonProperty("username")
    @NotBlank(message = "El username no puede estar vacío")
    private String username;

    @JsonProperty("password")
    @NotBlank(message = "El password no puede estar vacío")
    private String password;
}
