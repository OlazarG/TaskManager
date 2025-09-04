package TaskManager.Service;

import TaskManager.Dto.PaginatedResponse;
import TaskManager.Dto.SubTaskRequest;
import TaskManager.Dto.SubTaskResponse;
import TaskManager.Dto.TaskRequest;
import TaskManager.Dto.TaskResponse;
import TaskManager.Exception.EntityNotFoundException;
import TaskManager.Exception.ValidationException;
import TaskManager.Mapper.SubTaskMapper;
import TaskManager.Model.SubTaskModel;
import TaskManager.Model.TaskModel;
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
public class TaskService {
    private final TaskRepository taskRepository;
    private final SubTaskMapper subTaskMapper;

// Listar todas las tareas <------
    @Transactional(readOnly = true)
    public PaginatedResponse<TaskResponse> getAllTasks(int page, int limit, String sortBy, String order, String category){
        // Create Pageable with custom parameters
        Pageable pageable = createPageable(page, limit, sortBy, order);
        
        Page<TaskModel> taskPage;
        
        // Apply category filtering if provided
        if (category != null && !category.trim().isEmpty()) {
            taskPage = taskRepository.findByCategoryContainingIgnoreCase(category, pageable);
        } else {
            taskPage = taskRepository.findAll(pageable);
        }
        
        // Convert to TaskResponse and return custom format
        Page<TaskResponse> taskResponsePage = mapToTaskResponse(taskPage);
        return PaginatedResponse.from(taskResponsePage);
    }

    /**
     * Creates Pageable object with custom sorting parameters
     */
    private Pageable createPageable(int page, int limit, String sortBy, String order) {
        // Convert to 0-based page number (Spring uses 0-based)
        int pageNumber = Math.max(0, page - 1);
        
        // Validate and set limit
        int pageSize = Math.max(1, Math.min(100, limit)); // Max 100 items per page
        
        // Create Sort object
        Sort sort = createSort(sortBy, order);
        
        return PageRequest.of(pageNumber, pageSize, sort);
    }

    /**
     * Creates Sort object based on sortBy and order parameters
     */
    private Sort createSort(String sortBy, String order) {
        // Default sorting
        if (sortBy == null || sortBy.trim().isEmpty()) {
            return Sort.by(Sort.Direction.ASC, "taskId");
        }
        
        // Validate sortBy field
        String validatedSortBy = validateSortField(sortBy);
        
        // Determine sort direction
        Sort.Direction direction = "desc".equalsIgnoreCase(order) 
            ? Sort.Direction.DESC 
            : Sort.Direction.ASC;
            
        return Sort.by(direction, validatedSortBy);
    }

    /**
     * Validates and maps sort field names to actual entity field names
     */
    private String validateSortField(String sortBy) {
        return switch (sortBy.toLowerCase()) {
            case "id", "taskid" -> "taskId";
            case "name", "taskname" -> "taskName";
            case "category" -> "category";
            default -> "taskId"; // Default fallback
        };
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> getAllTasks(Pageable pageable){
        return mapToTaskResponse(taskRepository.findAll(pageable));
    }

    private Page<TaskResponse> mapToTaskResponse(Page<TaskModel> taskPageModel){
        return taskPageModel.map(this::convertTaskToResponse);

    }

    private TaskResponse convertTaskToResponse(TaskModel taskModel){
        return TaskResponse.builder()
                .taskId(taskModel.getTaskId())
                .taskName(taskModel.getTaskName())
                .category(taskModel.getCategory())
                .subTaskModelList(subTaskMapper.mapToSubTaskResponse(taskModel.getSubTasks()))
                .build();
    }

    // Listar todas las tareas ------>


    // Crear tareas con sub tareas <-----
    @Transactional
    public void createTask(TaskRequest taskRequest) {
        TaskModel taskModel = TaskModel.builder()
                .taskName(taskRequest.getTaskName())
                .category(taskRequest.getCategory())
                .build();

        if (taskRequest.getSubTasks() != null  && !taskRequest.getSubTasks().isEmpty()){
            List<SubTaskModel> subTasks = mapToSubTaskModel(taskRequest.getSubTasks(),taskModel);
            taskModel.setSubTasks(subTasks);
        }

        taskRepository.save(taskModel);
        log.info("Task {} is saved", taskModel.getTaskId());

    }

    private List<SubTaskModel> mapToSubTaskModel(List<SubTaskRequest> subTasksRequest, TaskModel taskModel){
        return subTasksRequest.stream().map(subTask -> mapSTFromRequest(subTask,taskModel)).toList();

    }

    private SubTaskModel mapSTFromRequest(SubTaskRequest subTaskRequest, TaskModel taskModel) {
        return SubTaskModel.builder().subTaskName(subTaskRequest.getSubTaskName())
                .task(taskModel)
                .build();

    }

    // Crear tareas con sub tareas ----->



    // Traer un Task por su id <--------
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Integer taskId){
        TaskModel task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task", taskId));

        return TaskResponse.builder().taskId(task.getTaskId())
                .taskName(task.getTaskName())
                .category(task.getCategory())
                .subTaskModelList(subTaskMapper.mapToSubTaskResponse(task.getSubTasks()))
                .build();

    }
    // Traer un Task por su id------->


    // Delete un task por su id <-------

    @Transactional
    public void deleteTaskById(Integer taskId){
        if (!taskRepository.existsById(taskId)){
            throw new EntityNotFoundException("Task", taskId);
        }
        taskRepository.deleteById(taskId);
    }

    // Delete  task por su id ------->


// Update task por id <--------
    @Transactional
    public TaskResponse updateTaskById(Integer taskId, String taskName){
            TaskModel taskExisting = taskRepository.findById(taskId)
                    .orElseThrow(() -> new EntityNotFoundException("Task", taskId));

            if (taskName != null && !taskName.trim().isEmpty()){
                taskExisting.setTaskName(taskName);
            } else {
                throw new ValidationException("The name of the task can´t be empty");
            }

            taskRepository.save(taskExisting);

            return TaskResponse.builder()
                    .taskId(taskExisting.getTaskId())
                    .taskName(taskExisting.getTaskName())
                    .category(taskExisting.getCategory())
                    .subTaskModelList(subTaskMapper.mapToSubTaskResponse(taskExisting.getSubTasks()))
                    .build();

    }
// Update task por id ---->

}
