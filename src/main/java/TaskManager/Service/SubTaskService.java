package TaskManager.Service;


import TaskManager.Dto.PaginatedResponse;
import TaskManager.Dto.SubTaskRequest;
import TaskManager.Dto.SubTaskResponse;
import TaskManager.Exception.EntityNotFoundException;
import TaskManager.Exception.ValidationException;
import TaskManager.Mapper.SubTaskMapper;
import TaskManager.Model.SubTaskModel;
import TaskManager.Model.TaskModel;
import TaskManager.Repository.SubTaskRepository;
import TaskManager.Repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubTaskService {

    private final SubTaskRepository subTaskRepository;
    private final TaskRepository taskRepository;
    private final SubTaskMapper subTaskMapper;



    // Crear sub tareas para una tarea por id ------->

    @Transactional
    public void createSubTask(Integer taskId, SubTaskRequest stRequest) {

        TaskModel taskExisting = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task", taskId));

        subTaskRepository.save( SubTaskModel.builder()
                .subTaskName(stRequest.getSubTaskName())
                .task(taskExisting)
                .build());
    }

    // Crear sub tareas para una tarea por id ------->


    // traer todas las sub tareas de una tarea por id ------->

    @Transactional(readOnly = true)
    public PaginatedResponse<SubTaskResponse> getAllSubTasks(Integer taskId, int page, int limit, String sortBy, String order) {
        TaskModel taskExisting = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task", taskId));

        // Create Pageable with custom parameters
        Pageable pageable = createPageable(page, limit, sortBy, order);
        
        Page<SubTaskModel> subTasksPage = subTaskRepository.findByTask_TaskId(taskId, pageable);
        Page<SubTaskResponse> subTaskResponsePage = subTasksPage.map(subTaskMapper::mapToSingleSubTaskResponse);
        
        return PaginatedResponse.from(subTaskResponsePage);
    }

    /**
     * Creates Pageable object with custom sorting parameters for subtasks
     */
    private Pageable createPageable(int page, int limit, String sortBy, String order) {
        int pageNumber = Math.max(0, page - 1);
        int pageSize = Math.max(1, Math.min(100, limit));
        Sort sort = createSort(sortBy, order);
        return PageRequest.of(pageNumber, pageSize, sort);
    }

    /**
     * Creates Sort object for subtasks
     */
    private Sort createSort(String sortBy, String order) {
        if (sortBy == null || sortBy.trim().isEmpty()) {
            return Sort.by(Sort.Direction.ASC, "subTaskId");
        }
        
        String validatedSortBy = validateSortField(sortBy);
        Sort.Direction direction = "desc".equalsIgnoreCase(order) 
            ? Sort.Direction.DESC 
            : Sort.Direction.ASC;
            
        return Sort.by(direction, validatedSortBy);
    }

    /**
     * Validates sort field names for subtasks
     */
    private String validateSortField(String sortBy) {
        return switch (sortBy.toLowerCase()) {
            case "id", "subtaskid" -> "subTaskId";
            case "name", "subtaskname" -> "subTaskName";
            default -> "subTaskId";
        };
    }

    @Transactional(readOnly = true)
    public Page<SubTaskResponse> getAllSubTasks(Integer taskId, Pageable pageable) {

        TaskModel taskExisting = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task", taskId));

        Page<SubTaskModel> subTasksPage = subTaskRepository.findByTask_TaskId(taskId, pageable);

        return subTasksPage.map(subTaskMapper::mapToSingleSubTaskResponse);
    }

    // traer todas las sub tareas de una tarea por id------->


    // traer  sub tarea por id ------->

    @Transactional(readOnly = true)
    public SubTaskResponse getSubTaskById(Integer taskId,Integer subTaskId) {

        TaskModel taskExisting = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task", taskId));


        SubTaskModel subtarea = taskExisting.getSubTasks().stream()
                .filter(sub -> sub.getSubTaskId().equals(subTaskId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("SubTask", subTaskId));

        return SubTaskResponse.builder()
                .subTaskId(subtarea.getSubTaskId())
                .subTaskName(subtarea.getSubTaskName())
                .build();

    }

    // traer sub tarea por id------->




    // actualizar  sub tarea por id ------->

    @Transactional
    public SubTaskResponse updateSubTaskById(Integer taskId,Integer subTaskId, String subTaskRequest) {

        TaskModel taskExisting = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task", taskId));

        if (subTaskRequest == null || subTaskRequest.trim().isEmpty()) {
            throw new ValidationException("The name of the sub-task can´t be empty");
        }

        SubTaskModel subtarea = taskExisting.getSubTasks().stream()
                .filter(sub -> sub.getSubTaskId().equals(subTaskId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("SubTask", subTaskId));

        subtarea.setSubTaskName(subTaskRequest);

        subTaskRepository.save(subtarea);

         return SubTaskResponse.builder()
                .subTaskId(subtarea.getSubTaskId())
                .subTaskName(subtarea.getSubTaskName())
                .build();

    }

    // actualizar sub tarea por id------->


    // eliminar  sub tarea por id ------->

    @Transactional
    public void deleteSubTaskById(Integer taskId,Integer subTaskId) {

        TaskModel taskExisting = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task", taskId));


        SubTaskModel subtarea = taskExisting.getSubTasks().stream()
                .filter(sub -> sub.getSubTaskId().equals(subTaskId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("SubTask", subTaskId));


        taskExisting.getSubTasks().remove(subtarea);

        taskRepository.save(taskExisting);

    }

    // eliminar sub tarea por id------->

}
