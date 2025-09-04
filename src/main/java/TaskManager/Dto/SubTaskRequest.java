package TaskManager.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubTaskRequest {

    @JsonProperty("sub_task_name")
    @NotBlank(message = "El nombre de la sub tarea no puede estar vacio")
    private String subTaskName;
}
