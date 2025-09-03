package TaskManager.Service;

import TaskManager.Dto.SubTaskRequest;
import TaskManager.Dto.SubTaskResponse;
import TaskManager.Dto.TaskRequest;
import TaskManager.Dto.TaskResponse;
import TaskManager.Mapper.SubTaskMapper;
import TaskManager.Model.SubTaskModel;
import TaskManager.Model.TaskModel;
import TaskManager.Repository.TaskRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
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
    private final SubTaskMapper subTaskMapper;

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
                .subTaskModelList(subTaskMapper.mapToSubTaskResponse(taskModel.getSubTasks()))
                .build();
    }

//    private List<SubTaskResponse> mapToSubTaskResponse(List<SubTaskModel> subTasks) {
//        return subTasks.stream().map(this::mapToResponseFromRequestST).toList();
//    }
//
//    private SubTaskResponse mapToResponseFromRequestST(SubTaskModel subTaskModel) {
//        return SubTaskResponse.builder( )
//                .subTaskName(subTaskModel.getSubTaskName())
//                .build();
//    }

    // Listar todas las tareas ------>


    // Crear tareas con sub tareas <-----
    public void createTask(TaskRequest taskRequest) throws BadRequestException {
        if (taskRequest.getTaskName().isEmpty()){
            throw new BadRequestException("El campo task_name no debe estar vacio");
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
                .orElseThrow(() -> new RuntimeException("El ID de la tarea ingresado no existe."));

        return TaskResponse.builder().taskId(task.getTaskId())
                .taskName(task.getTaskName())
                .subTaskModelList(subTaskMapper.mapToSubTaskResponse(task.getSubTasks()))
                .build();

    }
    // Traer un Task por su id------->


    // Delete un task por su id <-------

    public void deleteTaskById(Integer taskId){
        if (taskRepository.existsById(taskId)){
             taskRepository.deleteById(taskId);
        }else{
            throw new RuntimeException("El id dado no existe o ya fue eliminado");
        }
    }

    // Delete  task por su id ------->


// Update task por id <--------
    public TaskResponse updateTaskById(Integer taskId, String taskName){
            TaskModel taskExisting = taskRepository.findById(taskId)
                    .orElseThrow(() -> new NoSuchElementException("No se encontro el id  ingresado"));

            if (taskName != null){
                taskExisting.setTaskName(taskName);
            }

            taskRepository.save(taskExisting);

            return TaskResponse.builder()
                    .taskId(taskExisting.getTaskId())
                    .taskName(taskExisting.getTaskName())
                    .subTaskModelList(subTaskMapper.mapToSubTaskResponse(taskExisting.getSubTasks()))
                    .build();

    }
// Update task por id ---->

}
