package TaskManager.Controller;

import TaskManager.Dto.TaskRequest;
import TaskManager.Dto.TaskResponse;
import TaskManager.Model.TaskModel;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface TaskController {

    void createTask(TaskRequest taskRequest) throws BadRequestException;

    Page<TaskResponse> getAllTasks(Pageable pageable);

    TaskResponse getTaskById(Integer taskId);

    TaskResponse updateTaskById(Integer taskId, String taskName);
}
