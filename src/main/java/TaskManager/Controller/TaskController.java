package TaskManager.Controller;

import TaskManager.Dto.PaginatedResponse;
import TaskManager.Dto.TaskRequest;
import TaskManager.Dto.TaskResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TaskController {

    void createTask(TaskRequest taskRequest);

    PaginatedResponse<TaskResponse> getAllTasks(int page, int limit, String sortBy, String order, String category);

    // Backward compatibility - keep the old method
    Page<TaskResponse> getAllTasks(Pageable pageable);

    TaskResponse getTaskById(Integer taskId);

    void deleteTaskById(Integer taskId);

    TaskResponse updateTaskById(Integer taskId, String taskName);
}
