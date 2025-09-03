package TaskManager.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubTaskResponse {

    @JsonProperty("sub_task_id")
    private Integer subTaskId;

    @JsonProperty("sub_task_name")
    private String subTaskName;
}
