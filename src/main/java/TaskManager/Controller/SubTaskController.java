package TaskManager.Controller;

import TaskManager.Dto.PaginatedResponse;
import TaskManager.Dto.SubTaskRequest;
import TaskManager.Dto.SubTaskResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SubTaskController {

    void createSubTask(Integer taskId, SubTaskRequest subTaskRequest);

    PaginatedResponse<SubTaskResponse> getAllSubTasks(Integer taskId, int page, int limit, String sortBy, String order);

    // Backward compatibility - keep the old method
    Page<SubTaskResponse> getAllSubTasks(Integer taskId, Pageable pageable);

    SubTaskResponse getSubTaskById(Integer taskId, Integer subTaskId);

    SubTaskResponse updateSubTaskById(Integer taskId, Integer subTaskId, String subTaskName);

    void deleteSubTaskById(Integer taskId, Integer subTaskId);
}
