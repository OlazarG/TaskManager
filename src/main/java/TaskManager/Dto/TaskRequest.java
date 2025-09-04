package TaskManager.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskRequest {

    @JsonProperty("task_name")
    @NotBlank(message = "El nombre de la tarea no puede estar vacio")
    private String taskName;

    @JsonProperty("category")
    private String category;

    @JsonProperty("sub_tasks_list")
    @Valid
    private List<SubTaskRequest> subTasks;

}
