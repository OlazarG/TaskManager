package TaskManager.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
    private String taskName;

    @JsonProperty("sub_tasks_list")
    private List<SubTaskRequest> subTasks;

}
