package TaskManager.Controller;

import TaskManager.Dto.SubTaskRequest;
import TaskManager.Dto.SubTaskResponse;
import TaskManager.Service.SubTaskService;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SubTaskController {

    void createSubTask(Integer taskId, SubTaskRequest subTaskRequest) throws BadRequestException;

    Page<SubTaskResponse> getAllSubTasks(Integer taskId, Pageable pageable);

    SubTaskResponse getSubTaskById(Integer taskId, Integer subTaskId);

    SubTaskResponse updateSubTaskById(Integer taskId, Integer subTaskId, String subTaskName);

    void deleteSubTaskById(Integer taskId, Integer subTaskId);
}
