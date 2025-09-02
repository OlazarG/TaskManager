package TaskManager.Model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Builder;

@Builder
@Table(name = "sub_tasks")
@Entity

public class SubTaskModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("subTask_id")
    private Integer subTaskId;

    @JsonProperty("subTask")
    private String subTaskName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private TaskModel task;



}
