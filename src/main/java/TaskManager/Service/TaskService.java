package TaskManager.Service;

import TaskManager.Dto.SubTaskRequest;
import TaskManager.Dto.SubTaskResponse;
import TaskManager.Dto.TaskRequest;
import TaskManager.Dto.TaskResponse;
import TaskManager.Model.SubTaskModel;
import TaskManager.Model.TaskModel;
import TaskManager.Repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.config.Task;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {
    private final TaskRepository taskRepository;

// Listar todas las tareas <------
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
                .subTaskModelList(mapToSubTaskResponse(taskModel.getSubTasks()))
                .build();
    }

    private List<SubTaskResponse> mapToSubTaskResponse(List<SubTaskModel> subTasks) {
        return subTasks.stream().map(this::mapToResponseFromRequestST).toList();
    }

    private SubTaskResponse mapToResponseFromRequestST(SubTaskModel subTaskModel) {
        return SubTaskResponse.builder( )
                .subTaskName(subTaskModel.getSubTaskName())
                .build();
    }

    // Listar todas las tareas ------>


    // Crear tareas con sub tareas <-----
    public void createTask(TaskRequest taskRequest){
        if (taskRequest.getTaskName().isEmpty()){
            throw new IllegalArgumentException("The task must be have a title.");
        }

        TaskModel taskModel = TaskModel.builder()
                .taskName(taskRequest.getTaskName())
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
    public TaskResponse getTaskById(Integer taskId){
        TaskModel task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("El ID del producto ingresado no existe."));

        return TaskResponse.builder().taskId(task.getTaskId())
                .taskName(task.getTaskName())
                .subTaskModelList(mapToSubTaskResponse(task.getSubTasks()))
                .build();

    }
    // Traer un Task por su id------->


    // Delete un task por su id <-------

    public void deleteTaskById(Integer taskId){
        taskRepository.deleteById(taskId);
    }
    // Delete un task por su id ------->


}
