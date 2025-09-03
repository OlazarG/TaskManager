package TaskManager.Controller.Decorator;


import TaskManager.Controller.TaskController;
import TaskManager.Dto.SubTaskRequest;
import TaskManager.Dto.SubTaskResponse;
import TaskManager.Dto.TaskRequest;
import TaskManager.Dto.TaskResponse;
import TaskManager.Service.SubTaskService;
import TaskManager.Service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/task")
@RequiredArgsConstructor
public class TaskControllerDecorator implements TaskController {

    private final TaskService taskService;
    private final SubTaskService subTaskService;

    @Operation(summary = "Crea una nueva tarea con una sub lista de tareas", description = "Ingrese el nombre de la tarea y si desea la sub lista de tareas")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createTask(@RequestBody TaskRequest taskRequest) throws BadRequestException {
        taskService.createTask(taskRequest);
    }

    @Operation(summary = "Trae todas las tareas con sus respectivas sub lista de tarea")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<TaskResponse> getAllTasks(Pageable pageable){
        return taskService.getAllTasks(pageable);
    }


    @Operation(summary = "Ingresando el id de la tarea que desea, se buscara y traera dicha tarea si existe", description = "Ingrese el id de la tarea")
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponse getTaskById(@PathVariable("id") Integer taskId){
        return taskService.getTaskById(taskId);
    }

    @Operation(summary = "Elimine una tarea con su sub lista de tareas", description = "Ingrese el id de la tarea que desea eliminar")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteTaskById(@PathVariable("id")Integer taskId){
        taskService.deleteTaskById(taskId);
    }

    @Operation(summary = "Actualice una tarea existente ingresando el id de la misma", description = "Ingrese el id de la tarea y el nuevo nombre que desea darle")
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponse updateTaskById(@PathVariable("id") Integer taskId, @RequestParam String taskName){
        return taskService.updateTaskById(taskId,taskName);
    }


}
